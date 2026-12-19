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

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Locale


import android.location.Location
import android.location.LocationListener
import android.os.SystemClock
import androidx.lifecycle.compose.LifecycleResumeEffect

fun keyOf(s:String)=java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC)
    .lowercase(Locale.ROOT).filter {it.isLetterOrDigit()}

fun Visit.coordinates():Pair<Double,Double>? {
    val parts=geo.substringBefore(" (").split(",")
    if(parts.size!=2)return null
    val lat=parts[0].trim().toDoubleOrNull()?:return null
    val lon=parts[1].trim().toDoubleOrNull()?:return null
    if(lat !in -90.0..90.0 || lon !in -180.0..180.0)return null
    return lat to lon
}
fun Visit.point():Location? {
    val (lat,lon)=coordinates()?:return null
    return Location("report").apply {latitude=lat;longitude=lon}
}
fun Journal.reports()=visits.filter { !it.isRating && it.stage!=Stage.DRAFT && it.place.isNotBlank() }
    .distinctBy {keyOf(it.place)}
fun Journal.report(name:String)=reports().firstOrNull {keyOf(it.place)==keyOf(name)}
fun Journal.match(v:Visit):Visit? {
    if(v.isRating)return null
    val a=keyOf(v.place)
    if(a.isEmpty())return null
    return reports().firstOrNull { other ->
        val b=keyOf(other.place)
        other.id!=v.id && (a==b || (minOf(a.length,b.length)>=5 && (a.contains(b)||b.contains(a)) &&
            v.point()?.let {here -> other.point()?.distanceTo(here)?.let {it<=60} }==true))
    }
}
private fun Location.recent()=hasAccuracy() && accuracy<=75f &&
        SystemClock.elapsedRealtimeNanos()-elapsedRealtimeNanos in 0L..90000000000L
private fun Flow.onSite(v:Visit):Boolean {
    val p=fix?:return false
    val destination=v.point()?:return false
    return p.recent() && p.distanceTo(destination)<=100
}
@Composable fun Flow.ForegroundFix(){
    val ctx=LocalContext.current
    val manager=ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    var retry by remember {mutableIntStateOf(0)}
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){retry++}
    val allowed=ContextCompat.checkSelfPermission(ctx,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
    val needed=(j.nearby && j.alerts && j.signed && page in listOf("Home","updates","Map","place")) || page=="rate" || page=="ratingNotes" || (page.startsWith("ask") && visit?.isRating==true)
    LaunchedEffect(needed,retry){
        if(needed && !allowed && retry==0)permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    LifecycleResumeEffect(needed,retry){
        val listener=object:LocationListener{
            override fun onLocationChanged(location:Location){if(location.recent())fix=location}
            override fun onProviderEnabled(provider:String){}
            override fun onProviderDisabled(provider:String){fix=null}
            @Deprecated("Legacy platform callback")
            override fun onStatusChanged(provider:String,status:Int,extras:android.os.Bundle?){}
        }
        if(needed && ContextCompat.checkSelfPermission(ctx,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED){
            listOf(LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER).forEach {provider->
                runCatching { manager.requestLocationUpdates(provider,10000L,0f,listener) }
            }
        }
        onPauseOrDispose { manager.removeUpdates(listener);fix=null }
    }
    LaunchedEffect(fix){delay(90500);if(fix?.recent()!=true)fix=null}
}
@Composable fun Flow.NearbyPrompt(){
    if(!j.alerts)return
    if(!j.nearby){
        TextButton(onClick={j.nearby=true;j.save()}){Text(stringResource(R.string.enable_nearby))}
        return
    }
    val places=j.reports().filter {onSite(it)}
    if(places.isEmpty())Note(stringResource(if(fix==null)R.string.wait_signal else R.string.no_nearby))
    else Column(Modifier.semantics {liveRegion=LiveRegionMode.Polite},verticalArrangement=Arrangement.spacedBy(9.dp)){
        Label(stringResource(R.string.nearby_review))
        places.forEach {v->Item(v.place,stringResource(R.string.review_here),Icons.Default.Notifications){choose(v.place)}}
    }
}
@Composable fun AreaChoices(v:Visit,change:(String)->Unit){
    Label(stringResource(R.string.access_topics))
    val selected=v.areaTags.split("|").filter { it.isNotBlank() }.toSet()
    listOf(R.string.mobility,R.string.vision,R.string.hearing,R.string.other_access).forEach {res->
        val label=stringResource(res)
        Toggle(label,label in selected){on->change((if(on)selected+label else selected-label).joinToString("|"))}
    }
}
@Composable fun Flow.Report(report:Visit){
    val reviews=j.visits.filter {it.parent==report.id && it.stage!=Stage.DRAFT}
    val draft=j.visits.find {it.parent==report.id&&it.stage==Stage.DRAFT}
    val submitted=reviews.firstOrNull {it.stage!=Stage.UNCERTAIN}
    Tag(report.stage.label)
    if(report.areaTags.isNotEmpty())Note(report.areaTags.replace("|"," · "))
    if(report.findings.isNotBlank())Panel {
        Label(stringResource(R.string.original_check))
        Text(report.problem);Text(report.findings)
    }
    Note(reviewCount(reviews.size))
    if(submitted!=null){
        Item(stringResource(R.string.your_rating),submitted.rating,Icons.Default.CheckCircle){open(submitted)}
        if(submitted.stage==Stage.PENDING || submitted.stage==Stage.QUEUED){
            Alt(stringResource(R.string.revise_rating)){id=submitted.id;go("rate")}
        }
    }
    else if(report.point()!=null){
        Action(stringResource(R.string.rate_here)){
            val review=draft?:Visit(report.place,parent=report.id).also {j.update(it)}
            id=review.id;editing=false;go("rate")
        }
    }else Note(stringResource(R.string.no_geotag))
    if(reviews.size>1){
        Label(stringResource(R.string.community_ratings))
        reviews.filter {it.id!=submitted?.id}.forEach {r->Item(r.rating,r.stage.label+" · "+day(r.date),Icons.Default.Person){open(r)}}
    }
    Label(stringResource(R.string.visit_details))
    Summary(report,false)
}
@Composable fun Flow.Rate(v:Visit){
    val parent=j.visits.find {it.id==v.parent}?:return
    val present=onSite(parent)
    val ctx=LocalContext.current
    Title(stringResource(R.string.rating_title))
    Label(v.place)
    if(page=="rate")ContributorGallery(j,parent)
    if(!present){
        Note(stringResource(R.string.require_presence))
        Alt(stringResource(R.string.camera_settings)){
            ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+ctx.packageName)))
        }
    }else Tag(stringResource(R.string.present))
    if(v.stage!=Stage.DRAFT){
        Note(stringResource(R.string.revision_info))
        Action(stringResource(R.string.revise_rating),present){
            if(onSite(parent))j.update(v.copy(stage=Stage.DRAFT,comparedAnswers=emptyList()))
        }
        return
    }
    if(page=="rate"){
        Genuineness(v){j.update(v.copy(genuineness=it))}
        Action(stringResource(R.string.photo_begin),v.genuineness in 0..5 && j.originalPhotos(parent).isNotEmpty()){
            go("ask0")
        }
        TextButton(onClick={j.discard(v);tab("Home")}){Text(stringResource(R.string.discard_draft))}
        return
    }
    Panel {
        Label(stringResource(R.string.original_check))
        if(parent.problem.isNotBlank())Text(parent.problem)
        if(parent.findings.isNotBlank())Text(parent.findings)
        questions.forEachIndexed {i,q->
            Note(q.text)
            Text(parent.answers.getOrNull(i).orEmpty())
        }
    }
    Alt(stringResource(R.string.photo_edit)){go("rate")}
    Label(stringResource(R.string.was_correct))
    listOf(R.string.match_yes,R.string.match_partial,R.string.match_no,R.string.match_unsure).forEach {res->
        val answer=stringResource(res)
        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).clickable {j.update(v.copy(rating=answer))}.semantics {selected=v.rating==answer;role=Role.RadioButton},
            verticalAlignment=Alignment.CenterVertically){
            RadioButton(v.rating==answer,null);Spacer(Modifier.width(10.dp));Text(answer)
        }
    }
    Label(stringResource(R.string.observations))
    Note(stringResource(R.string.photo_notes))
    OutlinedTextField(v.findings,{j.update(v.copy(findings=it.take(500)))},label={Text(stringResource(R.string.required_findings))},modifier=Modifier.fillMaxWidth(),minLines=2)
    Note(stringResource(R.string.optional_evidence))
    if(v.photos.isNotEmpty())PhotoStrip(j,v)
    Alt(stringResource(if(v.photos.isEmpty())R.string.add_evidence else R.string.edit_evidence)){go("camera")}
    Action(stringResource(R.string.submit_rating),present && v.ratingReady){
        if(onSite(parent) && v.ratingReady && j.originalPhotos(parent).isNotEmpty()){
            j.update(v.copy(stage=if(j.offline)Stage.QUEUED else Stage.PENDING,date=System.currentTimeMillis(),location=parent.location,geo=parent.geo,comparedAnswers=parent.answers.toList()))
            go("thanks")
        }
    }
    TextButton(onClick={j.discard(v);go("place")}){Text(stringResource(R.string.discard_draft))}
}

@Composable fun reviewCount(n:Int)=if(n==1)stringResource(R.string.single_review) else stringResource(R.string.review_total,n)





