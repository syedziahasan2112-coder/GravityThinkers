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

fun Flow.advance(next:String){
    go(if(editing)"review" else next);editing=false
}
@Composable fun Flow.Quest(){
    val v=visit
    if(v==null){Action(stringResource(R.string.return_home)){tab("Home")};return}
    fun submit(stage:Stage){
        if(stage in listOf(Stage.PENDING,Stage.QUEUED,Stage.VERIFIED) && !v.observationsReady){
            editing=false
            j.update(v.copy(stage=Stage.DRAFT))
            go(if(v.isRating)"rate" else "observations")
            return
        }
        j.update(v.copy(stage=stage,verifiedAt=if(stage==Stage.VERIFIED)System.currentTimeMillis() else v.verifiedAt))
        go(if(stage==Stage.PENDING||stage==Stage.QUEUED)"thanks" else "status")
    }
    when {
        page=="rate" || page=="ratingNotes" -> Rate(v)
        page=="camera" -> Capture(v)
        page=="details" -> Details(v)
        page=="observations" -> Observations(v)
        page=="thanks" -> {
            Spacer(Modifier.height(18.dp))
            Icon(Icons.Default.CheckCircle,null,Modifier.size(76.dp),tint=MaterialTheme.colorScheme.primary)
            Title(stringResource(R.string.thank_you))
            Label(v.place)
            if(v.isRating) Text(stringResource(R.string.review_saved))
            else Text(stringResource(if(v.stage==Stage.QUEUED)R.string.queue_receipt else R.string.receipt,v.photos.size))
            if(v.isRating){Comparison(v);NextPhotoReview()}
            Note(stringResource(R.string.pending_points))
            Alt(stringResource(R.string.campus_leaderboard)){go("rank")}
            Action(stringResource(R.string.back_home)){tab("Home")}
            Alt(stringResource(R.string.visit_details)){go("status")}
        }
        page.startsWith("ask") -> {
            val n=page.last().digitToInt()
            val q=questions[n]
            Note(v.place+"  /  Question "+(n+1)+" of 4")
            LinearProgressIndicator(progress={(n+1)/4f},modifier=Modifier.fillMaxWidth())
            if(v.isRating)j.visits.find {it.id==v.parent}?.let {ContributorGallery(j,it,true)}
            Title(q.text)
            Note(stringResource(if(v.isRating)R.string.photo_independent else R.string.choose_what_you_observed_it_s_fine_to_be_un))
            (q.answers+"I couldn’t check").forEach { answer ->
                val selected=v.answers[n]==answer
                Surface(onClick={j.update(v.copy(answers=v.answers.changed(n,answer)))},
                    shape=rounded,color=if(selected)MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                    border=BorderStroke(if(selected)3.dp else 2.dp,if(selected)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier=Modifier.fillMaxWidth().then(if(selected)Modifier.printShadow(MaterialTheme.colorScheme.outline) else Modifier).semantics { this.selected=selected;role=Role.RadioButton }){
                    Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
                        RadioButton(selected,null);Spacer(Modifier.width(12.dp));Text(answer)
                    }
                }
            }
            Action(if(editing)"Save answer" else "Continue",v.answers[n].isNotBlank()){advance(if(n==3){if(v.isRating)"ratingNotes" else "slope"} else "ask"+(n+1))}
        }
        page=="slope" -> Slope { j.update(v.copy(slope=it));advance("review") }
        page=="review" -> {
            Title(stringResource(R.string.review_your_check))
            Label(v.place)
            if(!v.detailsReady)Alt(stringResource(R.string.place_location)){editing=false;go("details")}
            if(!v.observationsReady)Alt(stringResource(R.string.observations)){editing=false;go("observations")}
            if(j.match(v)!=null)Item(v.place,stringResource(R.string.review_here)){choose(j.match(v)!!.place)}
            Note(stringResource(R.string.tap_a_row_to_make_changes_this_demo_saves_e))
            Summary(v,true)
            Toggle(stringResource(R.string.simulate_offline),j.offline){j.offline=it;j.save()}
            Action(if(j.offline)"Queue on this device" else "Submit demo check",v.complete && j.match(v)==null){
                if(j.offline)submit(Stage.QUEUED) else go("sending")
            }
        }
        page=="sending" -> {
            Title(stringResource(R.string.saving_your_check))
            Note(stringResource(R.string.simulating_upload_no_data_leaves_this_phone))
            LinearProgressIndicator(Modifier.fillMaxWidth())
            LaunchedEffect(v.id){delay(850);submit(Stage.PENDING)}
        }
        page=="status" -> {
            Title(v.stage.label)
            Label(v.place)
            if(v.isRating){
                j.visits.find {it.id==v.parent}?.let {ContributorGallery(j,it,true)}
                Comparison(v)
                if(v.ratingReady && v.stage in listOf(Stage.PENDING,Stage.QUEUED)){
                    Alt(stringResource(R.string.photo_update)){go("rate")}
                }
            }
            if(v.isRating && !v.ratingReady && v.stage in listOf(Stage.PENDING,Stage.QUEUED)){
                Action(stringResource(R.string.photo_edit_legacy)){go("rate")}
            }else if(!v.observationsReady && v.stage in listOf(Stage.QUEUED,Stage.PENDING)){
                Note(stringResource(if(v.isRating)R.string.required_rating else R.string.required_report))
                Action(stringResource(R.string.observations)){
                    j.update(v.copy(stage=Stage.DRAFT))
                    editing=false
                    go(if(v.isRating)"rate" else "observations")
                }
            }else when(v.stage){
                Stage.DRAFT -> Action(stringResource(R.string.resume)){open(v)}
                Stage.QUEUED -> {
                    Note(stringResource(R.string.this_check_is_saved_locally_simulate_reconn))
                    Action(stringResource(R.string.reconnect_and_send_demo)){j.offline=false;j.save();go("sending")}
                }
                Stage.PENDING -> {
                    Note(stringResource(R.string.no_live_review_takes_place_pick_an_outcome))
                    Action(stringResource(R.string.simulate_verification),v.isRating||v.photos.any {it!="Skipped"}){submit(Stage.VERIFIED)}
                    if(!v.isRating && v.photos.all {it=="Skipped"})Note(stringResource(R.string.at_least_one_view_is_needed_for_demo_verifi))
                    if(!v.isRating) Alt(stringResource(R.string.request_retake_of_view_2)){submit(Stage.RETAKE)}
                    Alt(stringResource(R.string.mark_inconclusive)){submit(Stage.UNCERTAIN)}
                }
                Stage.RETAKE -> {
                    Text(stringResource(R.string.the_inside_path_was_unclear_capture_it_agai))
                    Action(stringResource(R.string.retake_inside_path)){
                        val kept=v.photos.filter {it.endsWith(".jpg")}
                        j.update(v.copy(photos=kept,stage=Stage.DRAFT,replaceSecond=kept.size>=2))
                        editing=true;go("camera")
                    }
                }
                Stage.VERIFIED -> {
                    Panel { Tag(stringResource(R.string.pow_tag)); Label(stringResource(R.string._50_demo_points)); Note(stringResource(R.string.impact_thanks)) }
                    Action(stringResource(R.string.view_my_impact)){tab("Impact")}
                }
                Stage.UNCERTAIN -> Note(stringResource(R.string.there_wasn_t_enough_evidence_no_points_were))
            }
            Alt(stringResource(R.string.back_home)){tab("Home")}
            if(!v.isRating) ReviewFeedback(v)
            Label(stringResource(R.string.visit_details))
            Summary(v,false)
        }
    }
    if(page !in listOf("thanks","sending","status") && (page!="camera" || v.photos.isNotEmpty())){
        TextButton(onClick={tab("Home")},modifier=Modifier.fillMaxWidth()){Text(stringResource(R.string.save_and_finish_later))}
    }
}
@Composable fun Flow.Summary(v:Visit,editable:Boolean){
    fun edit(p:String){editing=true;go(p)}
    @Composable fun entry(name:String,value:String,p:String){
        if(editable) Item(name,value,Icons.Default.Edit){edit(p)}
        else {Text(name,fontWeight=FontWeight.Bold);Note(value)}
    }
    if(v.photos.isNotEmpty()){
        var preview by remember { mutableIntStateOf(-1) }
        PhotoStrip(j,v){if(v.photos[it].endsWith(".jpg"))preview=it}
        if(preview in v.photos.indices)AlertDialog(onDismissRequest={preview=-1},
            title={Text(stringResource(R.string.nth_photo,preview+1))},
            text={Box(Modifier.fillMaxWidth().aspectRatio(1f)){Evidence(j,v.photos[preview],preview,true)}},
            confirmButton={TextButton(onClick={preview=-1}){Text(stringResource(R.string.close_preview))}})
    }
    if(v.isRating){
        Label(stringResource(R.string.was_correct));Text(v.rating)
        if(v.findings.isNotBlank())Text(v.findings)
        Item(v.place,stringResource(R.string.original_check)){choose(v.place)}
        return
    }
    if(v.areaTags.isNotBlank())Note(v.areaTags.replace("|"," · "))
    entry(stringResource(R.string.place_photos),stringResource(R.string.photo_count,v.photos.size),"camera")
    if(v.location.isNotBlank())entry(stringResource(R.string.place_location),v.place+" · "+v.location,"details")
    if(v.problem.isNotBlank())entry(stringResource(R.string.problem),v.problem,"observations")
    if(v.findings.isNotBlank())entry(stringResource(R.string.findings),v.findings,"observations")
    questions.forEachIndexed {i,q->entry(q.text,v.answers[i],"ask"+i)}
    entry("Ramp estimate",v.slope,"slope")
}
