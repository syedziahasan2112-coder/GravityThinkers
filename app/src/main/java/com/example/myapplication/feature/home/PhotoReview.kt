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
import kotlin.math.roundToInt
import java.io.File

data class Agreement(val matched:Int,val comparable:Int,val total:Int){
    val percentage:Int? get()=if(comparable==0)null else (100f*matched/comparable).roundToInt()
}
private fun comparableAt(i:Int,a:List<String>,b:List<String>):Boolean{
    val options=questions[i].answers
    return a.getOrNull(i) in options && b.getOrNull(i) in options
}
fun agreement(a:List<String>,b:List<String>):Agreement{
    val valid=questions.indices.filter {comparableAt(it,a,b)}
    return Agreement(valid.count {a[it]==b[it]},valid.size,questions.size)
}

fun Journal.originalPhotos(v:Visit)=v.photos.filter {it.endsWith(".jpg") && File(folder,it).isFile}
private fun Journal.photoReports()=reports().filter {it.stage in listOf(Stage.PENDING,Stage.VERIFIED) &&
    it.point()!=null && originalPhotos(it).isNotEmpty()}
private fun Journal.linked(report:Visit)=visits.firstOrNull {it.parent==report.id && it.stage!=Stage.UNCERTAIN}
private fun Journal.needsAssessment(report:Visit):Boolean{
    val review=linked(report)?:return true
    return review.stage==Stage.DRAFT || (review.stage!=Stage.VERIFIED && review.comparedAnswers.isEmpty())
}
private fun Flow.assess(report:Visit){
    val entry=j.linked(report)?:Visit(report.place,parent=report.id).also {j.update(it)}
    place=report.place;id=entry.id;editing=false
    go(if(j.needsAssessment(report))"rate" else "status")
}

@Composable fun Flow.PhotoQueue(){
    val reports=j.photoReports()
    val first=reports.firstOrNull {j.needsAssessment(it)}?:reports.firstOrNull()
    Row(verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.weight(1f)){Label(stringResource(R.string.photo_queue))}
        if(first!=null)TextButton(onClick={go("photoList")}){Text(stringResource(R.string.loop_all_activity))}
    }
    if(first==null)Note(stringResource(R.string.photo_no_reports))
    else Panel{
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
            Box(Modifier.size(86.dp).clip(rounded).background(ink).clickable { assess(first) }){
                Evidence(j,j.originalPhotos(first).first(),0)
            }
            Column(Modifier.weight(1f)){
                Text(first.place,fontWeight=FontWeight.Bold,fontSize=18.sp)
                Note(stringResource(R.string.photo_count_original,j.originalPhotos(first).size))
                Note(first.stage.label)
            }
        }
        val entry=j.linked(first)
        val label=when{
            entry==null -> R.string.photo_open
            entry.stage==Stage.DRAFT -> R.string.photo_resume
            j.needsAssessment(first) -> R.string.photo_edit_legacy
            else -> R.string.photo_completed
        }
        Action(stringResource(label)){assess(first)}
    }
    TextButton(onClick={go("samples")}){Text(stringResource(R.string.photo_practice))}
}
@Composable fun Flow.PhotoList(){
    Title(stringResource(R.string.photo_queue))
    val reports=j.photoReports()
    if(reports.isEmpty())Note(stringResource(R.string.photo_no_reports))
    reports.sortedByDescending {j.needsAssessment(it)}.forEach {report->
        Item(report.place,stringResource(R.string.photo_stage,j.linked(report)?.stage?.label?:stringResource(R.string.photo_new_review),
            j.originalPhotos(report).size),Icons.Default.Place){assess(report)}
    }
}
@Composable fun Flow.NextPhotoReview(){
    val next=j.photoReports().firstOrNull {it.id!=visit?.parent && j.needsAssessment(it)}
    if(next!=null)Alt(stringResource(R.string.photo_more)){assess(next)}
}

@Composable fun ContributorGallery(j:Journal,parent:Visit,compact:Boolean=false){
    val photos=remember(parent.id,parent.photos){j.originalPhotos(parent)}
    if(photos.isEmpty()){Note(stringResource(R.string.photo_missing));return}
    var i by rememberSaveable(parent.id){mutableIntStateOf(0)}
    val idx=i.coerceIn(photos.indices)
    var enlarged by rememberSaveable { mutableStateOf(false) }
    @Composable fun controls(){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
            IconButton(onClick={i=idx-1},enabled=idx>0){Icon(Icons.Default.KeyboardArrowLeft,stringResource(R.string.photo_previous))}
            Text(stringResource(R.string.photo_index,idx+1,photos.size),Modifier.semantics {liveRegion=LiveRegionMode.Polite},fontWeight=FontWeight.Bold)
            IconButton(onClick={i=idx+1},enabled=idx<photos.lastIndex){Icon(Icons.Default.KeyboardArrowRight,stringResource(R.string.photo_next_image))}
        }
    }
    if(!compact)Label(stringResource(R.string.photo_heading))
    val expand=stringResource(R.string.photo_expand)
    Box(Modifier.fillMaxWidth().height(if(compact)150.dp else 226.dp).clip(rounded).background(ink)
        .clickable(onClickLabel=expand){enlarged=true},contentAlignment=Alignment.Center){
        Evidence(j,photos[idx],idx,true)
    }
    controls()
    if(photos.size!=parent.photos.size)Note(stringResource(R.string.photo_missing_some))
    if(enlarged) androidx.compose.ui.window.Dialog(onDismissRequest={enlarged=false},
        properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false)){
        Surface(Modifier.fillMaxSize()){
            Column(Modifier.safeDrawingPadding().padding(12.dp)){
                Box(Modifier.fillMaxWidth().weight(1f),contentAlignment=Alignment.Center){Evidence(j,photos[idx],idx,true)}
                controls()
                Action(stringResource(R.string.photo_close)){enlarged=false}
            }
        }
    }
}
@Composable fun Genuineness(v:Visit,choose:(Int)->Unit){
    Label(stringResource(R.string.photo_auth))
    Note(stringResource(R.string.photo_help))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
        (1..5).forEach {n->
            val current=v.genuineness==n
            val desc=stringResource(R.string.photo_number,n)
            Box(Modifier.weight(1f).heightIn(min=50.dp).clip(rounded)
                .background(if(current)gold else MaterialTheme.colorScheme.surface)
                .border(if(current)3.dp else 1.dp,MaterialTheme.colorScheme.outline,rounded)
                .selectable(current,role=Role.RadioButton){choose(n)}.semantics {contentDescription=desc},contentAlignment=Alignment.Center){
                Text(n.toString(),fontWeight=FontWeight.Bold,color=if(current)ink else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Row(Modifier.fillMaxWidth().heightIn(min=48.dp).selectable(v.genuineness==0,role=Role.RadioButton){choose(0)},
        verticalAlignment=Alignment.CenterVertically){
        RadioButton(v.genuineness==0,null);Spacer(Modifier.width(10.dp));Text(stringResource(R.string.photo_unsure))
    }
}
@Composable fun Comparison(v:Visit){
    if(v.comparedAnswers.isEmpty()){Note(stringResource(R.string.photo_incomplete));return}
    val result=agreement(v.comparedAnswers,v.answers)
    var detail by rememberSaveable(v.id){mutableStateOf(false)}
    Panel {
        Label(stringResource(R.string.photo_agreement))
        Text(result.percentage?.let {stringResource(R.string.photo_score,it)}?:stringResource(R.string.photo_none),
            fontSize=22.sp,fontWeight=FontWeight.Bold)
        Note(stringResource(R.string.photo_fraction,result.matched,result.comparable,result.total-result.comparable))
        HorizontalDivider()
        Text(stringResource(R.string.photo_genuine),fontWeight=FontWeight.Bold)
        Text(if(v.genuineness==0)stringResource(R.string.photo_unsure) else stringResource(R.string.photo_number,v.genuineness))
        Note(stringResource(R.string.photo_explain))
        Toggle(stringResource(R.string.photo_details),detail){detail=it}
        if(detail)questions.forEachIndexed {i,q->
            HorizontalDivider()
            Text(q.text,fontWeight=FontWeight.Bold)
            val outcome=when{
                !comparableAt(i,v.comparedAnswers,v.answers)->R.string.photo_excluded
                v.comparedAnswers[i]==v.answers[i]->R.string.photo_match
                else->R.string.photo_differ
            }
            Tag(stringResource(outcome))
            Note(stringResource(R.string.photo_survey_answer,stringResource(R.string.photo_person),v.comparedAnswers.getOrNull(i).orEmpty()))
            Note(stringResource(R.string.photo_survey_answer,stringResource(R.string.photo_reviewer),v.answers.getOrNull(i).orEmpty()))
        }
    }
}

