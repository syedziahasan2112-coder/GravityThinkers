package com.example.myapplication.feature.home

import android.content.Context
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.activity.compose.BackHandler
import com.example.myapplication.mock.*
import kotlinx.coroutines.delay


import androidx.compose.foundation.selection.selectable

private val choices=listOf(R.string.match_yes,R.string.match_partial,R.string.match_no,R.string.match_unsure)
data class PracticeAnswer(val choice:Int=-1,val note:String="",val saved:Boolean=false){
    val valid get()=choice in choices.indices && note.isNotBlank()
}

fun Journal.remainingSamples()=reviewExamples.filter {practice[it.id]?.saved!=true}
fun Journal.nextExample()=remainingSamples().firstOrNull {it.id==currentExample}?:remainingSamples().firstOrNull()
fun Flow.practiceScreen(example:ReviewExample){
    j.currentExample=example.id
    j.savePractice()
    go("practice_"+example.id)
}
@Composable private fun Metric(number:Int,caption:Int,modifier:Modifier){
    Column(modifier.semantics(mergeDescendants=true){},horizontalAlignment=Alignment.CenterHorizontally) {
        Text(number.toString(),fontWeight=FontWeight.Bold,fontSize=27.sp,lineHeight=33.sp)
        Text(stringResource(caption),fontSize=14.sp,lineHeight=19.sp)
    }
}
@Composable fun Flow.ContributionOverview(){
    val submitted=j.visits.filter {it.stage!=Stage.DRAFT}
    val pending=submitted.count {it.stage in listOf(Stage.QUEUED,Stage.PENDING)}
    Row(verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.weight(1f)){Label(stringResource(R.string.loop_my_contributions))}
        TextButton(onClick={tab("Impact")}){Text(stringResource(R.string.loop_all_activity))}
    }
    val edge=MaterialTheme.colorScheme.outline
    Surface(onClick={tab("Impact")},modifier=Modifier.fillMaxWidth().printShadow(edge),shape=rounded,
        color=if(j.appearance=="High contrast")Color.Black else if(j.appearance=="Dark")slate else teal,
        contentColor=Color.White,border=BorderStroke(2.dp,edge)){
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
            Row(Modifier.fillMaxWidth()){
                Metric(submitted.count{!it.isRating},R.string.loop_report_total,Modifier.weight(1f))
                Metric(submitted.count{it.isRating},R.string.loop_rating_total,Modifier.weight(1f))
                Metric(j.verified,R.string.loop_verified_count,Modifier.weight(1f))
            }
            HorizontalDivider(color=Color.White.copy(.45f))
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                Text(stringResource(R.string.loop_pending_overview,pending,j.visits.size-submitted.size),Modifier.weight(1f),fontSize=14.sp,lineHeight=19.sp)
                Tag(stringResource(R.string.points_total,j.balance))
            }
        }
    }
}
@Composable fun Flow.ReviewQueue(){
    val next=j.nextExample()
    val done=reviewExamples.size-j.remainingSamples().size
    Row(verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.weight(1f)){Label(stringResource(R.string.loop_review_queue))}
        TextButton(onClick={go("samples")}){Text(stringResource(R.string.loop_all_activity))}
    }
    Panel{
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
            Tag(stringResource(R.string.loop_practice_label))
            Note(stringResource(R.string.loop_practice_progress,done,reviewExamples.size))
        }
        if(next!=null){
            Text(stringResource(next.name)+"  ·  "+stringResource(next.topic),fontSize=17.sp,fontWeight=FontWeight.Bold)
            Text(stringResource(next.report))
            Action(stringResource(if(j.practice[next.id]!=null)R.string.loop_practice_resume else R.string.loop_practice_start)){practiceScreen(next)}
        }else{
            Label(stringResource(R.string.loop_practice_finished))
            Action(stringResource(R.string.loop_practice_history)){go("samples")}
        }
    }
}
@Composable fun Flow.PracticeList(){
    Title(stringResource(R.string.loop_review_queue))
    Note(stringResource(R.string.loop_practice_info))
    val todo=j.remainingSamples()
    if(todo.isNotEmpty()){
        Label(stringResource(R.string.loop_practice_remaining,todo.size))
        todo.forEach { ex ->
            Item(stringResource(ex.name),stringResource(ex.topic),Icons.Default.Edit){practiceScreen(ex)}
        }
    }else{
        Label(stringResource(R.string.loop_practice_finished))
        Note(stringResource(R.string.loop_practice_hint))
        var confirm by rememberSaveable {mutableStateOf(false)}
        Alt(stringResource(R.string.loop_practice_reset)){confirm=true}
        if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text(stringResource(R.string.loop_practice_reset_title))},
            text={Text(stringResource(R.string.loop_practice_reset_note))},confirmButton={TextButton(onClick={
                confirm=false;j.practice.clear();j.currentExample="";j.savePractice()
            }){Text(stringResource(R.string.loop_practice_again))}},dismissButton={TextButton(onClick={confirm=false}){Text(stringResource(R.string.cancel))}})
    }
    if(todo.size<reviewExamples.size){
        Label(stringResource(R.string.loop_practice_history))
        reviewExamples.filter {it !in todo}.forEach {ex->
            val saved=j.practice.getValue(ex.id)
            Item(stringResource(ex.name),stringResource(choices[saved.choice]),Icons.Default.CheckCircle){practiceScreen(ex)}
        }
    }
}
@Composable fun Flow.Practice(){
    val example=reviewExamples.firstOrNull {it.id==page.substringAfter("_")}?:return
    val answer=j.practice[example.id]?:PracticeAnswer()
    val remaining=j.remainingSamples()
    fun update(entry:PracticeAnswer){
        j.practice[example.id]=entry
        j.savePractice()
    }
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
        Tag(stringResource(R.string.loop_practice_label))
        Note(stringResource(example.topic))
    }
    Title(stringResource(example.name))
    if(answer.saved) {
        Label(stringResource(R.string.loop_practice_saved))
        Text(stringResource(if(example.suggested==answer.choice)R.string.loop_practice_match else R.string.loop_practice_compare))
        Panel{
            Note(stringResource(R.string.loop_practice_response))
            Text(stringResource(choices[answer.choice]),fontWeight=FontWeight.Bold)
            Text(answer.note)
            HorizontalDivider()
            Note(stringResource(R.string.loop_practice_suggested))
            Text(stringResource(choices[example.suggested]),fontWeight=FontWeight.Bold)
            Text(stringResource(example.reason))
        }
        val next=j.nextExample()
        if(next!=null)Action(stringResource(R.string.loop_practice_next)){practiceScreen(next)}
        else Label(stringResource(R.string.loop_practice_finished))
        Alt(stringResource(R.string.loop_practice_list)){go("samples")}
        Alt(stringResource(R.string.back_home)){tab("Home")}
    }else Note(stringResource(R.string.loop_practice_info))
    Panel{
        Label(stringResource(R.string.loop_practice_original))
        Text(stringResource(example.report))
        HorizontalDivider()
        Label(stringResource(R.string.loop_practice_evidence))
        Text(stringResource(example.evidence))
    }
    if(!answer.saved){
        Label(stringResource(R.string.was_correct))
        Column {
            choices.forEachIndexed {index,label->
                val selected=index==answer.choice
                Row(Modifier.fillMaxWidth().heightIn(min=50.dp).selectable(selected,role=Role.RadioButton){
                    update(answer.copy(choice=index))
                },verticalAlignment=Alignment.CenterVertically){
                    RadioButton(selected,null);Spacer(Modifier.width(10.dp));Text(stringResource(label))
                }
            }
        }
        OutlinedTextField(value=answer.note,onValueChange={update(answer.copy(note=it.take(500)))},
            label={Text(stringResource(R.string.loop_practice_required))},placeholder={Text(stringResource(R.string.loop_practice_blank))},
            modifier=Modifier.fillMaxWidth(),minLines=2,maxLines=5)
        Action(stringResource(R.string.loop_practice_submit),answer.valid){
            if(answer.valid){
                update(answer.copy(saved=true,note=answer.note.trim()))
                go("feedback_"+example.id)
            }
        }
        if(remaining.size>1)Alt(stringResource(R.string.loop_practice_skip)){
            practiceScreen(remaining[(remaining.indexOf(example)+1)%remaining.size])
        }
    }
}

