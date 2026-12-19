package com.example.myapplication.feature.home

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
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


private val scrim=Color(0xAE101217)

@Composable fun CameraOverlay(
    journal:Journal,v:Visit,front:Boolean,countText:String,prompt:String,grid:Boolean,busy:Boolean,
    canShoot:Boolean,canContinue:Boolean,nextLabel:String,switchable:Boolean,hasFlash:Boolean,flash:Boolean,
    exit:()->Unit,help:()->Unit,roll:()->Unit,next:()->Unit,toggleGrid:()->Unit,toggleFlash:()->Unit,
    flip:()->Unit,capture:()->Unit
){
    val gridLabel=stringResource(R.string.cam_grid)
    val flashLabel=stringResource(R.string.cam_flash)
    val white=Color.White
    if(grid) Canvas(Modifier.fillMaxSize()){
        for(i in 1..2){
            val x=size.width*i/3
            val y=size.height*i/3
            drawLine(white.copy(.58f),Offset(x,0f),Offset(x,size.height),2f)
            drawLine(white.copy(.58f),Offset(0f,y),Offset(size.width,y),2f)
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Brush.verticalGradient(
        0f to Color.Black.copy(.55f),.23f to Color.Transparent,.65f to Color.Transparent,1f to Color.Black.copy(.84f)
    )).safeDrawingPadding().padding(horizontal=16.dp,vertical=10.dp)){
        val landscape=maxWidth>maxHeight
        val small=maxHeight<450.dp
        IconButton(exit,Modifier.align(Alignment.TopStart).background(scrim,CircleShape),enabled=!busy){
            Icon(Icons.Default.Close,stringResource(R.string.cam_close),tint=white)
        }
        Row(Modifier.align(Alignment.TopCenter).padding(top=5.dp).clip(CircleShape).background(scrim)
            .padding(horizontal=14.dp,vertical=8.dp).semantics(mergeDescendants=true){liveRegion=LiveRegionMode.Polite},
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
            Box(Modifier.size(8.dp).background(gold,CircleShape))
            Text(countText,color=white,fontWeight=FontWeight.Bold,fontSize=15.sp)
        }
        Column(Modifier.align(if(landscape)Alignment.CenterStart else Alignment.TopEnd)
            .padding(top=if(landscape)54.dp else 0.dp).clip(CircleShape).background(scrim)
            .verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally){
            if(switchable)IconButton(flip,enabled=!busy){
                Icon(Icons.Default.Refresh,stringResource(if(front)R.string.use_rear else R.string.use_front),tint=white)
            }
            if(hasFlash)IconToggleButton(flash,{toggleFlash()},enabled=!busy){
                Canvas(Modifier.size(23.dp).semantics {contentDescription=flashLabel}){
                    val w=size.width
                    drawPath(Path().apply{
                        moveTo(.57f*w,0f);lineTo(.14f*w,.57f*w);lineTo(.45f*w,.57f*w)
                        lineTo(.36f*w,w);lineTo(.88f*w,.37f*w);lineTo(.55f*w,.37f*w);close()
                    },if(flash)gold else white)
                }
            }
            IconToggleButton(grid,{toggleGrid()}){
                Canvas(Modifier.size(21.dp).semantics {contentDescription=gridLabel}){
                    val tint=if(grid)gold else white
                    drawRect(tint,style=androidx.compose.ui.graphics.drawscope.Stroke(1.6.dp.toPx()))
                    for(i in 1..2){
                        val p=size.width*i/3
                        drawLine(tint,Offset(p,0f),Offset(p,size.height),1.4.dp.toPx())
                        drawLine(tint,Offset(0f,p),Offset(size.width,p),1.4.dp.toPx())
                    }
                }
            }
            IconButton(help,enabled=!busy){Icon(Icons.Default.Info,stringResource(R.string.cam_help),tint=white)}
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(if(landscape).56f else 1f)
            .heightIn(max=if(small)maxHeight-60.dp else maxHeight*.48f).verticalScroll(rememberScrollState())
            .padding(bottom=if(small)0.dp else 18.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(if(small)6.dp else 16.dp)){
            Text(prompt,Modifier.background(scrim,RoundedCornerShape(18.dp)).padding(horizontal=14.dp,vertical=6.dp)
                .semantics {liveRegion=LiveRegionMode.Polite},color=white,fontSize=14.sp,lineHeight=19.sp,
                textAlign=androidx.compose.ui.text.style.TextAlign.Center)
            if(!v.isRating) Row(Modifier.widthIn(max=210.dp).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                repeat(10){i->Box(Modifier.weight(1f).height(4.dp).background(
                    if(i<v.photos.size)gold else white.copy(.4f),CircleShape))}
            }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly){
                val albumLabel=stringResource(R.string.cam_roll)
                Box(Modifier.size(56.dp).clip(CircleShape).background(scrim).border(2.dp,white,CircleShape)
                    .clickable(enabled=!busy,role=Role.Button,onClick=roll).padding(5.dp).clip(CircleShape)
                    .semantics {contentDescription=albumLabel},contentAlignment=Alignment.Center){
                    if(v.photos.isEmpty())Icon(Icons.Default.List,null,tint=white)
                    else Evidence(journal,v.photos.last(),v.photos.lastIndex)
                }
                val shutter=stringResource(R.string.take_photo)
                Box(Modifier.size(if(small)72.dp else 86.dp).clip(CircleShape)
                    .clickable(enabled=canShoot,role=Role.Button,onClick=capture)
                    .semantics {contentDescription=shutter}
                    .border(4.dp,white,CircleShape).padding(9.dp)
                    .background(white.copy(if(canShoot).91f else .23f),CircleShape),contentAlignment=Alignment.Center){
                    if(busy) CircularProgressIndicator(color=gold)
                }
                IconButton(next,Modifier.size(56.dp).background(if(canContinue)gold else scrim,CircleShape)
                    .border(2.dp,if(canContinue)gold else white.copy(.55f),CircleShape),enabled=canContinue){
                    Icon(Icons.Default.Check,nextLabel,Modifier.size(30.dp),tint=if(canContinue)ink else white.copy(.65f))
                }
            }
        }
    }
}

