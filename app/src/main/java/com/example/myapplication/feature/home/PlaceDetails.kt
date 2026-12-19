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

@Composable fun Flow.Details(v:Visit){
    val ctx=LocalContext.current
    var asked by rememberSaveable {mutableStateOf(false)}
    var looking by remember {mutableStateOf(false)}
    var message by remember {mutableIntStateOf(0)}
    var signal by remember {mutableStateOf<CancellationSignal?>(null)}
    fun granted()=ContextCompat.checkSelfPermission(ctx,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
    fun stop(){signal?.cancel();signal=null;looking=false}
    fun locate(){
        stop()
        val manager=ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val precise=ContextCompat.checkSelfPermission(ctx,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
        val providers=listOfNotNull(if(precise)LocationManager.GPS_PROVIDER else null,LocationManager.NETWORK_PROVIDER)
            .filter {runCatching {manager.isProviderEnabled(it)}.getOrDefault(false)}
        if(!granted()||providers.isEmpty()){message=R.string.manual_location;return}
        val request=CancellationSignal()
        signal=request;looking=true;message=0
        var pending=providers.size
        providers.forEach { provider ->
            runCatching {
                LocationManagerCompat.getCurrentLocation(manager,provider,request,ContextCompat.getMainExecutor(ctx)){fix->
                    if(signal===request){
                        pending--
                        if(fix!=null){
                            val coords=String.format(Locale.US,"%.5f, %.5f (±%.0f m)",fix.latitude,fix.longitude,fix.accuracy)
                            visit?.takeIf {it.id==v.id}?.let {j.update(it.copy(location=coords,geo=coords))}
                            stop()
                        } else if(pending==0){stop();message=R.string.manual_location}
                    }
                }
            }.onFailure{pending--;if(pending==0){stop();message=R.string.manual_location}}
        }
    }
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){
        if(granted())locate() else message=R.string.manual_location
    }
    fun request(){
        if(granted())locate() else permission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION))
    }
    DisposableEffect(Unit){onDispose {stop()}}
    LaunchedEffect(Unit){if(!asked&&v.location.isBlank()){asked=true;request()}}
    LaunchedEffect(signal){if(signal!=null){delay(12000);stop();message=R.string.manual_location}}
    Title(stringResource(R.string.where_check))
    Note(stringResource(R.string.location_info))
    OutlinedTextField(v.place,{j.update(v.copy(place=it.take(90)))},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text(stringResource(R.string.place_name))})
    OutlinedTextField(v.location,{stop();message=0;val value=it.take(180)
        val parsed=v.copy(geo=value)
        j.update(v.copy(location=value,geo=if(parsed.point()!=null)value else v.geo.takeIf {g->g.contains("±")}.orEmpty()))},modifier=Modifier.fillMaxWidth(),label={Text(stringResource(R.string.location_label))},maxLines=3)
    if(v.geo.isNotBlank() && v.geo!=v.location)Note(v.geo)
    if(v.point()==null&&!looking)Note(stringResource(R.string.geo_required))
    if(looking){LinearProgressIndicator(Modifier.fillMaxWidth());Note(stringResource(R.string.locating))}
    if(message!=0)Note(stringResource(message))
    Alt(stringResource(if(looking)R.string.enter_manually else R.string.locate_again)){if(looking)stop() else request()}
    val existing=j.match(v)
    if(existing!=null){
        Note(stringResource(R.string.exists_report))
        Item(existing.place,stringResource(R.string.review_here)){choose(existing.place)}
    }
    Action(stringResource(if(editing)R.string.return_review else R.string.observations),existing==null&&v.detailsReady&&!looking){

        j.update(v.copy(place=v.place.trim(),location=v.location.trim()))
        advance("observations")
    }
}
@Composable fun Flow.Observations(v:Visit){
    Title(stringResource(R.string.observations))
    Note(v.place)
    Note(stringResource(R.string.required_report))
    AreaChoices(v){j.update(v.copy(areaTags=it))}
    OutlinedTextField(v.problem,{j.update(v.copy(problem=it.take(500)))},modifier=Modifier.fillMaxWidth(),
        label={Text(stringResource(R.string.required_problem))},placeholder={Text(stringResource(R.string.problem_example))},minLines=3,maxLines=6)
    OutlinedTextField(v.findings,{j.update(v.copy(findings=it.take(750)))},modifier=Modifier.fillMaxWidth(),
        label={Text(stringResource(R.string.required_findings))},placeholder={Text(stringResource(R.string.findings_example))},minLines=3,maxLines=6)
    Note(stringResource(R.string.observe_hint))
    Action(stringResource(if(editing)R.string.return_review else R.string.start_questions),v.observationsReady){advance("ask0")}
}


