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

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.text.DateFormat
import java.util.Date

private val tabs = listOf("Home","Map","Check","Impact","Me")
private val icons = listOf(Icons.Default.Home,Icons.Default.Place,Icons.Default.Add,Icons.Default.Star,Icons.Default.Person)
class Flow(val j:Journal) {
    var page by mutableStateOf(if(j.signed)"Home" else "welcome")
    var fix by mutableStateOf<android.location.Location?>(null)
    var routeIndex by mutableIntStateOf(0)
    var seenRoute by mutableIntStateOf(-1)
    var id by mutableStateOf("")
    var place by mutableStateOf("")
    var editing by mutableStateOf(false)
    var origin by mutableStateOf("Home")
    val visit get()=j.visits.find { it.id==id }
    fun go(p:String){ page=p }
    fun tab(p:String){origin=p; editing=false;go(p)}
    fun startCamera(){
        origin=if(page in tabs && page!="Check")page else "Home"
        editing=false
        val draft=j.visits.firstOrNull {it.stage==Stage.DRAFT && it.place.isBlank()}
            ?: Visit("").also {j.update(it)}
        id=draft.id
        go("camera")
    }
    fun choose(p:String){place=p;go("place")}
    fun open(v:Visit) {id=v.id; editing=false;go(if(v.stage==Stage.DRAFT)v.next else "status")}
    fun back(){
        val p=page
        go(when {
            p.startsWith("practice_")||p.startsWith("feedback_") -> "samples"
            p=="review"||p=="status"||p=="thanks" -> origin
            p=="camera" && visit?.isRating==true -> "ratingNotes"
            p=="ratingNotes" -> "ask3"
            p=="ask0" && visit?.isRating==true -> "rate"
            p=="photoList" -> "Home"
            p=="rate" -> origin
            p=="camera" -> {
                visit?.takeIf {it.photos.isEmpty() && it.place.isBlank()}?.let {j.discard(it)}
                if(editing && visit?.complete==true)"review" else origin
            }
            p=="details" -> if(editing && visit?.complete==true)"review" else "camera"
            p=="observations" -> if(editing && visit?.complete==true)"review" else "details"
            p.startsWith("ask") && !editing -> if(p=="ask0")"observations" else "ask"+(p.last().digitToInt()-1)
            p=="slope" && !editing -> "ask3"
            p=="sending" -> "review"
            p.startsWith("shot")||p.startsWith("ask")||p=="slope" -> if(editing)"review" else origin
            p=="place"||p=="add" -> if(origin=="Home")"Check" else origin
            p=="code" -> "login"
            p=="intro"||p=="login"||p=="register" -> "welcome"
            p=="access" -> if(j.signed)"Me" else if(j.name.isBlank())"welcome" else "intro"
            p=="wallet"||p=="rank"||p=="badge" -> "Impact"
            p=="edit"||p=="privacy"||p=="help" -> "Me"
            else -> "Home"
        })
        editing=false
    }
}
@Composable fun ContributorHome() {
    val context=LocalContext.current
    val j=remember { Journal(context) }
    val f=rememberSaveable(saver=listSaver<Flow,Any>(
        save={listOf(it.page,it.id,it.place,it.editing,it.origin,it.routeIndex,it.seenRoute)},
        restore={a->Flow(j).apply {page=a[0] as String;id=a[1] as String;place=a[2] as String;editing=a[3] as Boolean;origin=a[4] as String;routeIndex=a.getOrNull(5) as? Int ?: 0;seenRoute=a.getOrNull(6) as? Int ?: -1}}
    )){Flow(j)}
    val page=f.page
    val root=page in tabs
    BackHandler(page!="Home" && page!="welcome"){ f.back() }
    val view=LocalView.current
    SideEffect {
        (context as? android.app.Activity)?.window?.let { win ->
            WindowCompat.getInsetsController(win,view).apply {
                isAppearanceLightStatusBars=page!="camera" && j.appearance!="Dark"
                isAppearanceLightNavigationBars=page!="camera" && j.appearance!="Dark"
            }
        }
    }
    Look(j.appearance){
        f.ForegroundFix()
        val shooting=f.visit
        if(page=="camera" && shooting!=null) f.Capture(shooting)
        else Scaffold(topBar={
            Row(Modifier.fillMaxWidth().statusBarsPadding().rule(MaterialTheme.colorScheme.outline).padding(horizontal=12.dp).heightIn(min=56.dp),
                verticalAlignment=Alignment.CenterVertically){
                if(!root && page!="welcome") IconButton(onClick=f::back){ Icon(Icons.AutoMirrored.Filled.ArrowBack,"Back") }
                else Masthead()
                Wordmark(Modifier.weight(1f))
                DemoBadge(j.offline)
                if(root && j.alerts) IconButton(onClick={f.go("updates")}){Icon(Icons.Default.Notifications,"Notifications")}
            }
        },bottomBar={
            if(root) TabStrip(tabs,icons,page){if(it=="Check")f.startCamera() else f.tab(it)}
        }) { inset ->
            key(page){
                Column(Modifier.fillMaxSize().padding(inset).paperDots().imePadding().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=12.dp),
                    verticalArrangement=Arrangement.spacedBy(14.dp)){
                    when(page) {
                        "Home","Map","Check","place","add","updates" -> f.Discovery()
                        "Impact","wallet","rank","badge" -> f.Impact()
                        "Me","welcome","intro","login","register","code","edit","access","help","privacy" -> f.Account()
                        "photoList" -> f.PhotoList()
                        "samples" -> f.PracticeList()
                        else -> if(page.startsWith("practice_")||page.startsWith("feedback_")) f.Practice() else f.Quest()
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
@Composable fun Flow.Discovery(){
    val unfinished=j.visits.filter { it.stage in listOf(Stage.DRAFT,Stage.RETAKE,Stage.QUEUED,Stage.PENDING) }
    when(page){
        "Home" -> {
            Title("Hi, "+j.name.substringBefore(" "))
            ContributionOverview()
            Action(stringResource(R.string.check_a_place)){startCamera()}
            PhotoQueue()
            NearbyPrompt()
            val recent=j.visits.sortedByDescending {it.date}.take(3)
            if(recent.isNotEmpty()){
                Label(stringResource(R.string.loop_recent_activity))
                recent.forEach { VisitRow(it) }
            }
            val older=unfinished.filterNot {it in recent}
            if(older.isNotEmpty()){
                Label(stringResource(R.string.continue_a_check))
                older.take(2).forEach {VisitRow(it)}
            }
            Label(stringResource(R.string.nearby_on_campus))
            campus.take(2).forEach { p -> Item(p.name,p.distance+"  ·  "+p.area,isNew=p.fresh && j.visits.none {it.place==p.name}){choose(p.name)} }
            Alt(stringResource(R.string.explore_all_places)){tab("Map")}
            Label(stringResource(R.string.today_s_challenge))
            Note(if(j.visits.any { it.stage==Stage.VERIFIED && day(it.date)==day(System.currentTimeMillis()) })"Completed • One verified visit today" else "Get one campus check verified today.")
        }
        "updates" -> {
            Title(stringResource(R.string.notifications))
            NearbyPrompt()
            if(j.visits.isEmpty()) Note(stringResource(R.string.updates_will_appear_here_after_your_first_c))
            j.visits.forEach { VisitRow(it) }
        }
        "Map","Check" -> {
            var query by rememberSaveable { mutableStateOf("") }
            var fresh by rememberSaveable { mutableStateOf(false) }
            if(page=="Map"){
                GeographicMap()
                var showExample by rememberSaveable { mutableStateOf(false) }
                Toggle(stringResource(R.string.example_route),showExample){showExample=it}
                if(showExample)CampusRoute()
                Label(stringResource(R.string.map_places))
            }else Title("Choose a place")
            OutlinedTextField(query,{query=it},label={Text(stringResource(R.string.search_places))},modifier=Modifier.fillMaxWidth(),singleLine=true,leadingIcon={Icon(Icons.Default.Search,null)})

            Toggle(stringResource(R.string.only_places_needing_a_first_check),fresh){fresh=it}
            val list=(j.reports().map { Place(it.place,it.stage.label,"",false) }+campus+j.places.map {Place(it,"Added on this device","",true)}).distinctBy {keyOf(it.name)}
            val matches=list.filter { (it.name+" "+it.area).contains(query.trim(),true) && (!fresh||j.report(it.name)==null) }
            if(matches.isEmpty()) Note(stringResource(R.string.no_matches_try_another_name_or_add_this_pla))
            matches.filterNot { page=="Map" && query.isBlank() && j.report(it.name)?.point()!=null }.forEach { p ->
                val index=campus.indexOf(p)
                Item((if(page=="Map"&&index>=0)"${index+1}. " else "")+p.name,
                    listOf(p.area,p.distance).filter {it.isNotBlank()}.joinToString("  ·  "),isNew=p.fresh && j.visits.none {it.place==p.name}){choose(p.name)}
            }
            Alt(stringResource(R.string.add_a_missing_place)){go("add")}
        }
        "add" -> {
            Title(stringResource(R.string.add_a_place))
            var text by rememberSaveable { mutableStateOf("") }
            OutlinedTextField(text,{text=it.take(70)},singleLine=true,label={Text(stringResource(R.string.place_name))},modifier=Modifier.fillMaxWidth())
            val exists=(campus.map {it.name}+j.places+j.reports().map {it.place}).any {keyOf(it)==keyOf(text)}
            if(exists) Note(stringResource(R.string.this_place_already_exists_find_it_in_the_li))
            Action(stringResource(R.string.add_to_my_list),text.trim().length>=2&&!exists){j.places.add(text.trim());j.save();choose(text.trim())}
        }
        "place" -> {
            Title(place)
            campus.find {it.name==place}?.let { Note(it.area+"  ·  "+it.distance+" away in the demo") }
            val published=j.report(place)
            if(published!=null){Report(published);return}
            val draft=j.visits.find {keyOf(it.place)==keyOf(place) && it.stage==Stage.DRAFT && !it.isRating}
            Panel {
                Label(stringResource(R.string.access_quest))
                Text(stringResource(R.string.label_1_show_three_views_of_the_place))
                Text(stringResource(R.string.label_2_answer_four_short_questions))
                Text(stringResource(R.string.label_3_optionally_measure_a_ramp))
                Note(stringResource(R.string.take_your_time_your_draft_saves_as_you_go_u))
            }
            Note(stringResource(R.string.confirm_this_is_the_place_you_want_to_check))
            Action(if(draft==null)"Confirm and start" else "Resume check"){
                val v=draft?:Visit(place).also {j.update(it)}
                open(v)
            }
            Alt(stringResource(R.string.choose_another_place)){tab("Check")}
        }
    }
}
fun day(time:Long):String=DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(time))
@Composable fun Flow.VisitRow(v:Visit){
    Item(v.place.ifBlank {stringResource(R.string.unnamed_visit)},(if(v.isRating)"Review · " else "")+v.stage.label+"  ·  "+day(v.date),if(v.stage==Stage.VERIFIED)Icons.Default.CheckCircle else Icons.Default.Edit){ open(v) }
}
