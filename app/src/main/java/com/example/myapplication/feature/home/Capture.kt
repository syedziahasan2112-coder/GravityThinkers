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
import android.graphics.BitmapFactory
import android.hardware.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import java.util.UUID
import kotlin.math.*
import androidx.camera.core.CameraSelector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.graphicsLayer
import android.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable fun tilt(flat:Boolean):Float? {
    val context=LocalContext.current
    val manager=remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    var degrees by remember { mutableStateOf<Float?>(null) }
    DisposableEffect(flat){
        val sensor=manager.getDefaultSensor(Sensor.TYPE_GRAVITY)?:manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener=object:SensorEventListener{
            override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int){}
            override fun onSensorChanged(e:SensorEvent){
                val (x,y,z)=e.values
                degrees=Math.toDegrees(if(flat) atan2(hypot(x,y),z).toDouble() else atan2(abs(x),abs(y)).toDouble()).toFloat()
            }
        }
        if(sensor!=null) manager.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }
    return degrees
}

@Composable fun Slope(done:(String)->Unit){
    Title(stringResource(R.string.check_a_ramp))
    Note(stringResource(R.string.optional_only_if_safe_and_within_reach_lay))
    val angle=tilt(true)
    var running by remember { mutableStateOf(false) }
    var result by rememberSaveable { mutableStateOf("") }
    val latest by rememberUpdatedState(angle)
    LaunchedEffect(running){
        if(running){
            val data=mutableListOf<Float>()
            repeat(20){delay(100);latest?.let {data.add(it)}}
            result=if(data.size==20 && data.max()-data.min()<2 && data.max()<45)
                "%.1f°".format(data.average()) else "Unsteady reading"
            running=false
        }
    }
    Panel {
        Label(if(running)"Hold still…" else "Phone angle")
        Text(result.ifEmpty {angle?.let {"%.1f°".format(it)}?:"No sensor reading"},fontSize=30.sp)
        Note(stringResource(R.string.an_estimate_only_this_cannot_certify_ramp_s))
        if(running) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    Action(stringResource(R.string.measure_for_2_seconds),!running&&angle!=null){result="";running=true}
    if(result.endsWith("°")) Alt("Use estimate · "+result){done(result)}
    Alt(stringResource(R.string.skip_measurement)){done("Skipped")}
}


@Composable fun CameraGlyph(){
    Canvas(Modifier.size(24.dp)){
        val u=size.width/24
        drawRoundRect(ink,Offset(u,5*u),Size(22*u,16*u),CornerRadius(3*u))
        drawRoundRect(ink,Offset(7*u,2*u),Size(10*u,6*u),CornerRadius(2*u))
        drawCircle(Color.White,4*u,Offset(12*u,13*u),style=Stroke(2*u))
        drawCircle(Color.White,u,Offset(19*u,8*u))
    }
}
@Composable fun Evidence(j:Journal,token:String,i:Int,large:Boolean=false){
    val preview by produceState<Pair<android.graphics.Bitmap,Float>?>(null,token,large){
        value=withContext(Dispatchers.IO){
            runCatching {
                val path=File(j.folder,token).path
                val rotation=when(ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION,1)){
                    3->180f;6->90f;8->270f;else->0f
                }
                val options=BitmapFactory.Options().apply { inJustDecodeBounds=true }
                BitmapFactory.decodeFile(path,options)
                val max=if(large)1280 else 240
                options.inJustDecodeBounds=false;options.inSampleSize=1
                while(maxOf(options.outWidth,options.outHeight)>max*options.inSampleSize)options.inSampleSize*=2
                BitmapFactory.decodeFile(path,options)?.let {it to rotation}
            }.getOrNull()
        }
    }
    val pair=preview
    val label=stringResource(R.string.nth_photo,i+1)
    if(pair!=null) Image(pair.first.asImageBitmap(),label,Modifier.fillMaxSize().graphicsLayer {rotationZ=pair.second},
        contentScale=if(large)ContentScale.Fit else ContentScale.Crop)
    else Icon(Icons.Default.Info,label)
}

@Composable fun PhotoStrip(j:Journal,v:Visit,choose:((Int)->Unit)?=null){
    val scroll=rememberScrollState()
    LaunchedEffect(v.photos.size){scroll.scrollTo(scroll.maxValue)}
    Row(Modifier.fillMaxWidth().horizontalScroll(scroll),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        v.photos.forEachIndexed { i,path ->
            Box(Modifier.size(66.dp).clip(rounded).background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp,MaterialTheme.colorScheme.outline,rounded)
                .then(if(choose!=null) Modifier.clickable{choose(i)} else Modifier),contentAlignment=Alignment.Center){
                if(path.endsWith(".jpg"))Evidence(j,path,i) else Text(path)
                Text((i+1).toString(),Modifier.align(Alignment.BottomStart).background(ink).padding(horizontal=4.dp),color=Color.White,fontSize=12.sp)
            }
        }
    }
}

@Composable fun Flow.Capture(v:Visit){
    val ctx=LocalContext.current
    val owner=LocalLifecycleOwner.current
    val executor=ContextCompat.getMainExecutor(ctx)
    var granted by remember {mutableStateOf(ContextCompat.checkSelfPermission(ctx,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)}
    var asked by rememberSaveable {mutableStateOf(false)}
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted=it}
    LaunchedEffect(Unit){if(!granted&&!asked){asked=true;permission.launch(Manifest.permission.CAMERA)}}
    var front by rememberSaveable {mutableStateOf(false)}
    var busy by remember {mutableStateOf(false)}
    var warning by remember {mutableIntStateOf(0)}
    var selected by rememberSaveable {mutableIntStateOf(-1)}
    var replace by rememberSaveable {mutableIntStateOf(if(v.replaceSecond)1 else -1)}
    var discard by remember {mutableStateOf(false)}
    val count=v.photos.size
    val allowed=count<(if(v.isRating)1 else 10)||replace in v.photos.indices

    var guide by rememberSaveable {mutableStateOf(false)}
    var album by rememberSaveable {mutableStateOf(false)}
    var flash by rememberSaveable {mutableStateOf(false)}
    var grid by rememberSaveable {mutableStateOf(false)}
    val proceed:()->Unit={
        if(v.isRating) go("ratingNotes")
        else if(editing&&v.complete) advance("details")
        else {editing=false;go("details")}
    }
    val canContinue=(v.isRating || v.enoughPhotos) && replace<0 && !busy
    val title=stringResource(if(v.isRating)R.string.optional_evidence else R.string.photo_hint)
    val countText=if(v.isRating)stringResource(R.string.cam_single,count) else stringResource(R.string.photo_count,count)
    BackHandler(busy){}
    if(granted){
        val controller=remember { LifecycleCameraController(ctx).apply {setEnabledUseCases(CameraController.IMAGE_CAPTURE)} }
        var attached by remember {mutableStateOf(true)}
        var ready by remember {mutableStateOf(false)}
        var switchable by remember {mutableStateOf(false)}
        DisposableEffect(owner){
            controller.initializationFuture.addListener({
                if(attached)runCatching {
                    controller.initializationFuture.get()
                    val rear=controller.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                    val selfie=controller.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                    switchable=rear && selfie
                    front=if(switchable) front else selfie
                    controller.cameraSelector=if(front)CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                    controller.bindToLifecycle(owner)
                    ready=true
                }.onFailure {warning=R.string.no_camera}
            },executor)
            onDispose {attached=false;controller.unbind()}
        }

        val hasFlash=ready && controller.cameraInfo?.hasFlashUnit()==true
        val nextLabel=stringResource(when {
            v.isRating -> R.string.back_rating
            editing && v.complete -> R.string.return_review
            else -> R.string.name_place
        })
        val prompt=when {
            warning!=0 -> stringResource(warning)
            replace>=0 -> stringResource(R.string.cam_replace,replace+1)
            !allowed -> stringResource(if(v.isRating)R.string.photo_attached else R.string.full_roll)
            v.isRating -> stringResource(R.string.cam_optional)
            count<5 -> stringResource(R.string.more_photos,5-count)
            else -> stringResource(R.string.cam_ready)
        }
        Box(Modifier.fillMaxSize().background(Color.Black)){
            AndroidView(factory={PreviewView(it).apply {
                implementationMode=PreviewView.ImplementationMode.COMPATIBLE
                this.controller=controller
            }},modifier=Modifier.fillMaxSize())
            CameraOverlay(
                j,v,front,countText,prompt,grid,busy,allowed && ready && !busy,canContinue,nextLabel,
                switchable,hasFlash,flash && hasFlash,
                exit={back()}, help={guide=true}, roll={album=true}, next=proceed,
                toggleGrid={grid=!grid},toggleFlash={flash=!flash},
                flip={
                runCatching {
                    controller.cameraSelector=if(front)CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                    front=!front;flash=false;warning=0
                }.onFailure {warning=R.string.no_camera}

                },
                capture={
                    busy=true;warning=0
                    val file=File(j.folder,UUID.randomUUID().toString()+".jpg")
                    fun failed(){file.delete();busy=false;warning=R.string.capture_failed}
                    runCatching {
                        controller.imageCaptureFlashMode=if(hasFlash && flash) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                        controller.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(),executor,object:ImageCapture.OnImageSavedCallback{
                            override fun onImageSaved(r:ImageCapture.OutputFileResults){
                                if(!attached||visit?.id!=v.id||v.stage!=Stage.DRAFT){file.delete();return}
                                val photos=if(replace in v.photos.indices)v.photos.changed(replace,file.name) else v.photos+file.name
                                if(photos.size<=(if(v.isRating)1 else 10)) j.update(v.copy(photos=photos,replaceSecond=v.replaceSecond && replace!=1)) else file.delete()
                                busy=false;replace=-1
                            }
                            override fun onError(e:ImageCaptureException){failed()}
                        })
                    }.onFailure{failed()}

                })
        }
    } else {
        Surface(Modifier.fillMaxSize(),color=ink,contentColor=Color.White){
            Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement=Arrangement.spacedBy(16.dp)){
                IconButton(onClick={back()}){Icon(Icons.Default.Close,stringResource(R.string.cam_close))}
                Label(stringResource(R.string.place_photos))
                Text(title)
                Text(stringResource(R.string.permission_note))
                Alt(stringResource(R.string.open_camera)){permission.launch(Manifest.permission.CAMERA)}
                Alt(stringResource(R.string.camera_settings)){
                    ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+ctx.packageName)))
                }
                androidx.lifecycle.compose.LifecycleResumeEffect(Unit){
                    granted=ContextCompat.checkSelfPermission(ctx,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED
                    onPauseOrDispose {}
                }
                if(count>0) PhotoStrip(j,v){if(!v.replaceSecond)selected=it}
                if(canContinue) Action(stringResource(if(v.isRating)R.string.back_rating else R.string.name_place),click=proceed)
                Alt(stringResource(R.string.cam_help)){guide=true}
            }
        }
    }
    if(guide || album) AlertDialog(onDismissRequest={guide=false;album=false},
        title={Text(stringResource(R.string.place_photos)+"  "+countText)},
        text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)){
            if(count>0)PhotoStrip(j,v){if(!v.replaceSecond){selected=it;album=false;guide=false}}
            Text(title)
            Text(stringResource(R.string.photo_privacy))
            if(replace>=0 && !v.replaceSecond) Alt(stringResource(R.string.keep_previous_view)){replace=-1;guide=false;album=false}
            if(!v.isRating) TextButton(onClick={guide=false;album=false;discard=true}){Text(stringResource(R.string.discard_draft))}
        }},
        confirmButton={TextButton(onClick={guide=false;album=false}){Text(stringResource(R.string.cam_resume))}})
    if(selected in v.photos.indices){
        val i=selected
        AlertDialog(onDismissRequest={selected=-1},title={Text(stringResource(R.string.nth_photo,i+1))},
            text={Column{
                Box(Modifier.fillMaxWidth().aspectRatio(1f),contentAlignment=Alignment.Center){Evidence(j,v.photos[i],i,true)}
                TextButton(onClick={selected=-1;j.update(v.copy(photos=v.photos.filterIndexed {n,_->n!=i}));replace=-1}){Text(stringResource(R.string.remove_photo))}
            }},
            confirmButton={TextButton(onClick={replace=i;selected=-1}){Text(stringResource(R.string.retake_photo))}},
            dismissButton={TextButton(onClick={selected=-1}){Text(stringResource(R.string.close_preview))}})
    }
    if(discard)AlertDialog(onDismissRequest={discard=false},title={Text(stringResource(R.string.confirm_discard))},
        confirmButton={TextButton(onClick={j.discard(v);tab("Home")}){Text(stringResource(R.string.discard_draft))}},
        dismissButton={TextButton(onClick={discard=false}){Text(stringResource(R.string.keep_draft))}})
}
