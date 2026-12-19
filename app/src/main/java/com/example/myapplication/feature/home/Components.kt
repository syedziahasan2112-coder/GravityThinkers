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

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable

import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import kotlinx.coroutines.launch

val ink = Color(0xFF16161D)
val paper = Color(0xFFF3EEE3)
val tomato = Color(0xFFE4572E)
val gold = Color(0xFFE9B44C)
val teal = Color(0xFF2E7D7A)
val slate = Color(0xFF3B4B6B)
val mint = Color(0xFFB4F4D4)
val rounded = RoundedCornerShape(6.dp)
val modes = listOf("Clear","High contrast","Colour-safe","Calm","Easy reading","Dark")
private val bebas = FontFamily(Font(R.font.bebas_neue))
private val dm = FontFamily(Font(R.font.dm_sans))
private val appearance = staticCompositionLocalOf { "Clear" }
private val display: FontFamily @Composable get() = if(appearance.current=="Easy reading") dm else bebas
private val headlineWeight: FontWeight @Composable get() = if(display==dm) FontWeight.Bold else FontWeight.Normal
private val accent: Color @Composable get() = when(appearance.current){
    "High contrast" -> Color.White
    "Calm" -> Color(0xFFD0E5DC)
    "Colour-safe" -> gold
    else -> tomato
}
private val type = Typography().run {
    copy(bodyLarge=bodyLarge.copy(fontFamily=dm),bodyMedium=bodyMedium.copy(fontFamily=dm),
        bodySmall=bodySmall.copy(fontFamily=dm),titleLarge=titleLarge.copy(fontFamily=bebas),
        titleMedium=titleMedium.copy(fontFamily=dm),titleSmall=titleSmall.copy(fontFamily=dm),
        labelLarge=labelLarge.copy(fontFamily=dm),labelMedium=labelMedium.copy(fontFamily=dm),
        labelSmall=labelSmall.copy(fontFamily=dm),headlineSmall=headlineSmall.copy(fontFamily=bebas))
}
@Composable fun Look(mode:String, content:@Composable ()->Unit) {
    val high=mode=="High contrast"
    val canvas=when(mode) {
        "Calm" -> Color(0xFFF0F5F0)
        "High contrast" -> Color.White
        else -> paper
    }
    val outline=if(high) Color.Black else ink
    val scheme=if(mode=="Dark") darkColorScheme(
        primary=gold,onPrimary=ink,background=ink,surface=Color(0xFF26262F),
        onBackground=paper,onSurface=paper,surfaceVariant=slate,onSurfaceVariant=paper,
        outline=paper,secondary=gold,secondaryContainer=slate,onSecondaryContainer=paper)
    else lightColorScheme(background=canvas,onBackground=outline,surface=if(high) Color.White else Color(0xFFFFFBF2),
        onSurface=outline,primary=when(mode) {"High contrast"->Color.Black;"Calm"->Color(0xFF20504F);else->slate},
        onPrimary=Color.White,onSurfaceVariant=if(high) Color.Black else slate,
        surfaceVariant=if(high) Color(0xFFE3E3E3) else Color(0xFFFFE1A3),outline=outline,
        secondary=slate,secondaryContainer=gold,onSecondaryContainer=ink)
    val density=LocalDensity.current
    CompositionLocalProvider(appearance provides mode,LocalDensity provides Density(density.density,density.fontScale * if(mode=="Easy reading") 1.15f else 1f)) {
        MaterialTheme(colorScheme=scheme,typography=type,shapes=Shapes(small=rounded,medium=rounded,large=rounded),content=content)
    }
}
fun Modifier.printShadow(color:Color)=drawBehind {
    val offset=3.dp.toPx()
    drawRoundRect(color,Offset(offset,offset),size,CornerRadius(6.dp.toPx()))
}
fun Modifier.rule(color:Color,top:Boolean=false)=drawBehind {
    val y=if(top) 1.dp.toPx() else size.height-1.dp.toPx()
    drawLine(color,Offset(0f,y),Offset(size.width,y),2.dp.toPx())
}
@Composable fun Modifier.paperDots():Modifier {
    if(appearance.current !in listOf("Clear","Dark","Colour-safe"))return this
    val tint=MaterialTheme.colorScheme.onBackground.copy(.075f)
    return drawBehind {
        val step=7.dp.toPx()
        var y=step/2
        while(y<size.height){
            var x=step/2
            while(x<size.width){drawCircle(tint,.68.dp.toPx(),Offset(x,y));x+=step}
            y+=step
        }
    }
}
@Composable fun Title(s:String) {
    val size=if(display==dm) 29 else 40
    Text(s,Modifier.semantics { heading(); paneTitle=s },fontFamily=display,fontSize=size.sp,
        lineHeight=(size+3).sp,letterSpacing=.25.sp,fontWeight=headlineWeight)
}
@Composable fun Label(s:String) {
    val size=if(display==dm) 19 else 26
    Text(s,Modifier.semantics { heading() },fontFamily=display,fontSize=size.sp,lineHeight=(size+3).sp,
        letterSpacing=.4.sp,fontWeight=headlineWeight)
}
@Composable fun Note(s:String)=Text(s,color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=15.sp,lineHeight=21.sp)
@Composable fun Tag(s:String,background:Color=gold) {
    Text(s,Modifier.background(background,RoundedCornerShape(3.dp)).border(1.5.dp,ink,RoundedCornerShape(3.dp))
        .padding(horizontal=7.dp,vertical=2.dp),color=ink,fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.Bold,letterSpacing=.7.sp)
}
@Composable fun Action(s:String,enabled:Boolean=true,click:()->Unit) {
    val colors=MaterialTheme.colorScheme
    Button(onClick=click,enabled=enabled,shape=rounded,
        colors=ButtonDefaults.buttonColors(containerColor=accent,contentColor=ink),
        border=BorderStroke(2.dp,colors.outline),
        modifier=Modifier.fillMaxWidth().heightIn(min=54.dp).then(if(enabled)Modifier.printShadow(colors.outline) else Modifier)){
        Text(s,fontSize=17.sp,fontWeight=FontWeight.Bold,letterSpacing=0.sp)
    }
}
@Composable fun Alt(s:String,click:()->Unit) {
    OutlinedButton(onClick=click,shape=rounded,border=BorderStroke(2.dp,MaterialTheme.colorScheme.outline),
        colors=ButtonDefaults.outlinedButtonColors(containerColor=MaterialTheme.colorScheme.surface,contentColor=MaterialTheme.colorScheme.onSurface),
        modifier=Modifier.fillMaxWidth().heightIn(min=50.dp)){
        Text(s,fontSize=16.sp,fontWeight=FontWeight.Bold)
    }
}
@Composable fun Panel(content:@Composable ColumnScope.()->Unit) {
    Surface(shape=rounded,modifier=Modifier.fillMaxWidth(),border=BorderStroke(2.dp,MaterialTheme.colorScheme.outline)){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp),content=content)
    }
}
@Composable fun Item(title:String,sub:String,icon:ImageVector=Icons.Default.Place,isNew:Boolean=false,click:()->Unit) {
    val line=MaterialTheme.colorScheme.outline
    Surface(onClick=click,shape=rounded,modifier=Modifier.fillMaxWidth().printShadow(line),border=BorderStroke(2.dp,line)){
        Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            val fill=if(icon==Icons.Default.Place) gold else if(icon==Icons.Default.Star) accent else Color(0xFFBBD9CE)
            Box(Modifier.size(42.dp).background(fill,rounded).border(1.6.dp,ink,rounded),contentAlignment=Alignment.Center){
                Icon(icon,null,tint=ink)
            }
            Column(Modifier.weight(1f)){
                Text(title,fontWeight=FontWeight.Bold,fontSize=17.sp,lineHeight=22.sp,letterSpacing=0.sp)
                if(sub.isNotEmpty()) Note(sub)
            }
            if(isNew && LocalDensity.current.fontScale<1.25f) Tag(stringResource(R.string.new_tag))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight,null)
        }
    }
}
@Composable fun Toggle(title:String,on:Boolean,change:(Boolean)->Unit){
    Row(Modifier.fillMaxWidth().toggleable(on,role=Role.Switch,onValueChange=change).heightIn(min=48.dp),
        verticalAlignment=Alignment.CenterVertically){ Text(title,Modifier.weight(1f)); Switch(on,null) }
}
@Composable fun Masthead(){
    Box(Modifier.padding(horizontal=7.dp).size(32.dp).background(accent,rounded).border(2.dp,ink,rounded),contentAlignment=Alignment.Center){
        Icon(Icons.Default.Check,null,tint=ink)
    }
}
@Composable fun Wordmark(modifier:Modifier){
    val brand=stringResource(R.string.app_name)
    val highlight=if(appearance.current=="Clear") Color(0xFFBC3828) else MaterialTheme.colorScheme.onBackground
    Text(buildAnnotatedString {append(brand.take(5));withStyle(SpanStyle(color=highlight)){append(brand.drop(5))}},modifier,fontFamily=display,fontWeight=headlineWeight,
        fontSize=if(display==dm)18.sp else 29.sp,lineHeight=31.sp,letterSpacing=.4.sp)
}
@Composable fun Hero(j:Journal) {
    val edge=MaterialTheme.colorScheme.outline
    val plain=appearance.current=="High contrast"
    val fill=when(appearance.current){"High contrast"->Color.Black;"Colour-safe","Dark"->slate;"Calm"->Color(0xFF365C59);else->teal}
    Box(Modifier.fillMaxWidth().printShadow(edge).clip(rounded).background(fill).border(2.dp,edge,rounded)){
        if(!plain && appearance.current!="Calm") Canvas(Modifier.matchParentSize()){
            val r=minOf(size.width*.103f,size.height*.246f)
            val center=Offset(size.width*.81f,size.height*.5f)
            val step=6.dp.toPx()
            var x=size.width*.6f
            while(x<size.width){
                var y=0f
                while(y<size.height){
                    drawCircle(ink.copy(.22f),((x/size.width-.6f)*3.6f).dp.toPx(),Offset(x,y))
                    y+=step
                }
                x+=step
            }
            val pen=2.dp.toPx()
            for(i in 0..15){
                val a=i*Math.PI/8;val dir=Offset(kotlin.math.cos(a).toFloat(),kotlin.math.sin(a).toFloat())
                drawLine(paper,center+dir*r*1.18f,center+dir*r*(if(i%2==0)1.48f else 1.33f),pen)
            }
            drawCircle(ink,r,center+Offset(pen*1.5f,pen*1.5f))
            drawCircle(gold,r,center);drawCircle(ink,r,center,style=Stroke(pen))
            val corner=center+Offset(-.13f*r,.32f*r)
            drawLine(ink,center+Offset(-.46f*r,-.01f*r),corner,r*.17f,StrokeCap.Round)
            drawLine(ink,corner,center+Offset(.49f*r,-.34f*r),r*.17f,StrokeCap.Round)
        }
        Column(Modifier.fillMaxWidth(if(plain||appearance.current=="Calm")1f else .69f).padding(horizontal=16.dp,vertical=15.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
                Tag(stringResource(R.string.level_tag,1+j.verified/5),if(plain)Color.White else gold)
                Text(stringResource(R.string.points_total,j.balance),color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp)
            }
            Text(stringResource(R.string.verified_total,j.verified),color=Color.White,fontFamily=display,
                fontSize=if(display==dm)24.sp else 34.sp,lineHeight=37.sp,fontWeight=headlineWeight)
            Row(Modifier.fillMaxWidth().semantics {progressBarRangeInfo=ProgressBarRangeInfo((j.verified%5).toFloat(),0f..5f)},horizontalArrangement=Arrangement.spacedBy(4.dp)){
                repeat(5){i-> Box(Modifier.weight(1f).height(10.dp).background(if(i<j.verified%5)gold else paper).border(1.5.dp,ink)) }
            }
            Text(stringResource(R.string.next_level,5-j.verified%5),color=Color.White,fontSize=14.sp,lineHeight=19.sp)
        }
    }
}
private val lemon=Color(0xFFFFD50D)
private val sky=Color(0xFF42A5FF)
private val coral=Color(0xFFFF5351)
private val green=Color(0xFF2BD379)

@Composable fun DemoBadge(offline:Boolean){
    Row(Modifier.background(Color.White,CircleShape).border(1.5.dp,ink,CircleShape).padding(horizontal=10.dp,vertical=3.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
        Box(Modifier.size(9.dp).background(if(offline)gold else green,CircleShape).border(1.dp,ink,CircleShape))
        Text(stringResource(if(offline)R.string.offline_badge else R.string.demo_badge),color=ink,fontSize=14.sp,lineHeight=18.sp,fontWeight=FontWeight.Medium)
    }
}
@Composable fun TabStrip(tabs:List<String>,icons:List<ImageVector>,page:String,select:(String)->Unit){
    val c=MaterialTheme.colorScheme
    val colors=listOf(lemon,sky,coral,green,Color(0xFFBFA7F7))
    Row(Modifier.fillMaxWidth().background(c.background).rule(c.outline,true).navigationBarsPadding().padding(top=10.dp,bottom=6.dp,start=4.dp,end=4.dp)){
        tabs.forEachIndexed { i,t ->
            val chosen=page==t
            val fill=when(appearance.current){"Calm"->Color(0xFFCEE2DC);"High contrast"->if(chosen)lemon else Color.White;else->colors[i]}
            Column(Modifier.weight(1f).selectable(chosen,role=Role.Tab){select(t)}.heightIn(min=64.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
                Box(Modifier.size(43.dp).drawBehind{
                    val d=if(chosen)1.dp.toPx() else 3.dp.toPx()
                    drawCircle(ink,center=center+Offset(d,d))
                }.background(fill,CircleShape).border(if(chosen)3.dp else 2.dp,ink,CircleShape),
                    contentAlignment=Alignment.Center){if(i==2) CameraGlyph() else Icon(icons[i],null,Modifier.size(23.dp),tint=ink)}
                Text(t,Modifier.then(if(chosen)Modifier.rule(c.onBackground) else Modifier).padding(bottom=2.dp),fontSize=13.sp,lineHeight=17.sp,fontWeight=if(chosen)FontWeight.Bold else FontWeight.Medium,color=c.onSurface,letterSpacing=0.sp)
            }
        }
    }
}

// A new revision is delivered only by the sample feed, never by recomposition.
private data class RouteNotice(val pin:Int,val delta:Int,val directions:Int,val source:Int)
private val sampleRoutes=listOf(
    RouteNotice(2,R.string.route_lift_delta,R.string.route_lift,R.string.lift_source),
    RouteNotice(1,R.string.route_ramp_delta,R.string.route_ramp,R.string.ramp_source),
    RouteNotice(3,R.string.route_gate_delta,R.string.route_gate,R.string.gate_source)
)
@Composable fun Flow.CampusRoute(){
    val revision=routeIndex
    val notice=sampleRoutes[revision%sampleRoutes.size]
    val first=remember(revision){seenRoute<0}
    val changed=remember(revision){seenRoute!=revision}
    val motion=appearance.current !in listOf("Calm","Easy reading","High contrast")
    val c=MaterialTheme.colorScheme
    val pins=listOf(Offset(.09f,.84f),Offset(.36f,.55f),Offset(.61f,.31f),Offset(.86f,.31f))
    val colors=listOf(sky,green,lemon,coral)
    val ring=remember(revision){Animatable(0f)}
    val bob=remember(revision){Animatable(0f)}
    val scales=remember(revision){List(4){i->Animatable(if(changed && motion && first)0f else 1f)}}
    LaunchedEffect(revision,motion){
        seenRoute=revision
        if(changed && motion){
            scales.forEachIndexed {i,scale ->
                if(first||notice.pin==i)launch {
                    delay(if(first)i*85L else 0)
                    if(!first)scale.snapTo(.82f)
                    scale.animateTo(1f,spring(dampingRatio=.53f,stiffness=365f))
                }
            }
            delay(if(first)260 else 0)
            launch { ring.animateTo(1f,tween(950,easing=LinearOutSlowInEasing)) }
            repeat(2) {
                bob.animateTo(-4f,tween(590,easing=FastOutSlowInEasing))
                bob.animateTo(0f,tween(590,easing=FastOutSlowInEasing))
            }
        }else{
            scales.forEach{it.snapTo(1f)}
            bob.snapTo(0f)
        }
    }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.weight(1f)){Label(stringResource(R.string.campus_route))}
        Text(stringResource(R.string.sample_map),color=c.onSurfaceVariant,fontSize=13.sp)
    }
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min=207.dp,max=310.dp).aspectRatio(1.53f)
        .printShadow(c.outline).clip(rounded).background(Color(0xFFEDE6D5)).border(2.dp,c.outline,rounded)){
        val w=maxWidth;val h=maxHeight
        Canvas(Modifier.fillMaxSize()){
            val a=size.width;val b=size.height
            fun point(x:Float,y:Float)=Offset(a*x,b*y)
            fun block(x:Float,y:Float,width:Float,height:Float,color:Color)=drawRect(color,point(x,y),Size(a*width,b*height))
            block(.45f,.56f,.22f,.33f,Color(0xFFBCE6AC))
            block(.72f,.46f,.2f,.43f,Color(0xFFCEE6F4))
            block(.08f,.12f,.19f,.26f,Color(0xFFE5DDC9))
            block(.17f,0f,.035f,1f,Color.White)
            block(.54f,0f,.035f,1f,Color.White)
            block(0f,.13f,1f,.048f,Color.White)
            block(0f,.7f,1f,.048f,Color.White)
            val line=Path().apply {
                moveTo(.09f*a,.84f*b)
                if(notice.pin==1){lineTo(.36f*a,.84f*b)}else{lineTo(.09f*a,.55f*b)}
                lineTo(.36f*a,.55f*b)
                if(notice.pin==3){lineTo(.61f*a,.55f*b)}else{lineTo(.36f*a,.31f*b)}
                lineTo(.61f*a,.31f*b)
                lineTo(.86f*a,.31f*b)
            }
            drawPath(line,ink,style=Stroke(10.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round))
            val measure=PathMeasure().apply { setPath(line,false) }
            val count=(measure.length/10.dp.toPx()).toInt().coerceAtLeast(1)
            for(n in 1 until count) drawCircle(lemon,2.5.dp.toPx(),measure.getPosition(n*measure.length/count))
        }
        pins.forEachIndexed { i,p ->
            val fresh=i==notice.pin
            val description=stringResource(R.string.map_pin,i+1,campus[i].name)+(if(fresh)" · "+stringResource(R.string.new_tag) else "")
            Box(Modifier.offset(w*p.x-24.dp,h*p.y-24.dp).size(48.dp)
                .clickable(role=Role.Button){choose(campus[i].name)}
                .semantics {contentDescription=description},contentAlignment=Alignment.Center) {
                if(fresh)Canvas(Modifier.matchParentSize()){
                    drawCircle(lemon.copy(.44f),28.dp.toPx())
                    val t=ring.value
                    if(t>0f && t<1f)drawCircle(lemon.copy(1-t), (22+19*t).dp.toPx(),style=Stroke(4.dp.toPx()))
                }
                Box(Modifier.graphicsLayer {
                    scaleX=scales[i].value;scaleY=scaleX
                    if(fresh)translationY=bob.value.dp.toPx()
                }.size(if(i==0)26.dp else 38.dp).drawBehind {
                    drawCircle(ink,center=center+Offset(2.dp.toPx(),3.dp.toPx()))
                }.background(colors[i],CircleShape).border(2.dp,ink,CircleShape),contentAlignment=Alignment.Center){
                    when(i){
                        1 -> MobilityMark()
                        2 -> LiftMark()
                        3 -> Icon(Icons.Default.Place,null,Modifier.size(23.dp),tint=ink)
                    }
                }
                if(fresh) Box(Modifier.align(Alignment.TopCenter).offset(x=if(i==3)0.dp else 11.dp,y=(-25).dp)){
                    Text(stringResource(R.string.new_tag),Modifier.background(coral,RoundedCornerShape(3.dp)).border(1.5.dp,ink,RoundedCornerShape(3.dp)).padding(horizontal=5.dp,vertical=1.dp),
                        color=ink,fontFamily=bebas,fontSize=14.sp,lineHeight=16.sp,maxLines=1,letterSpacing=.6.sp)
                }
            }
        }
    }
    Surface(Modifier.fillMaxWidth().printShadow(c.outline).semantics { liveRegion=LiveRegionMode.Polite },
        shape=rounded,border=BorderStroke(2.dp,c.outline)){
        Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                Label(stringResource(R.string.route_updated))
                Box(Modifier.padding(top=2.dp)){Tag(stringResource(notice.delta),lemon)}
            }
            Text(stringResource(notice.directions),fontSize=17.sp,lineHeight=23.sp,letterSpacing=0.sp)
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                Icon(Icons.Default.CheckCircle,null,Modifier.size(17.dp),tint=c.onSurfaceVariant)
                Note(stringResource(notice.source))
            }
        }
    }
    Alt(stringResource(R.string.next_route)){routeIndex++}
}
@Composable private fun MobilityMark(){
    Canvas(Modifier.size(23.dp)){
        val u=size.width/24
        val pen=u*2
        fun pt(x:Int,y:Int)=Offset(u*x,u*y)
        drawCircle(ink,u*2.5f,pt(8,4))
        drawArc(ink,0f,285f,false,pt(2,10),Size(11*u,11*u),style=Stroke(pen))
        val points=listOf(pt(8,7),pt(9,14),pt(16,14),pt(19,20),pt(22,19))
        points.zipWithNext {a,b-> drawLine(ink,a,b,pen,StrokeCap.Round) }
        drawLine(ink,pt(9,10),pt(15,10),pen,StrokeCap.Round)
    }
}
@Composable private fun LiftMark(){
    Canvas(Modifier.size(22.dp)){
        val u=size.width/24
        fun pt(x:Int,y:Int)=Offset(x*u,y*u)
        drawRect(ink,pt(5,2),Size(u*14,u*20),style=Stroke(u*2))
        listOf(9 to 6,15 to 18).forEach { (a,b)->
            drawLine(ink,pt(9,a),pt(12,b),u*2,StrokeCap.Round)
            drawLine(ink,pt(12,b),pt(15,a),u*2,StrokeCap.Round)
        }
    }
}



