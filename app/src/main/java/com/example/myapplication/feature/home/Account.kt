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

@Composable fun Flow.Account(){
    fun start(name:String){
        j.name=name;j.signed=true;j.save();tab("Home")
    }
    when(page){
        "welcome" -> {
            Spacer(Modifier.height(12.dp))
            Icon(Icons.Default.CheckCircle,null,Modifier.size(72.dp),tint=MaterialTheme.colorScheme.primary)
            Title(stringResource(R.string.make_campus_easier_to_explore))
            Text(stringResource(R.string.check_an_entrance_describe_the_path_inside),fontSize=18.sp,lineHeight=27.sp)
            Note(stringResource(R.string.local_preview_no_account_or_location_needed))
            Action(stringResource(R.string.try_as_a_contributor)){start(j.name.ifBlank {"Explorer"})}
            Alt(stringResource(R.string.set_up_my_profile)){go("register")}
            TextButton(onClick={go("login")}){Text(stringResource(R.string.try_demo_sign_in))}
            Alt(stringResource(R.string.accessibility_and_display)){go("access")}
        }
        "register","edit","login" -> {
            var value by rememberSaveable { mutableStateOf(j.name) }
            Title(when(page){"edit"->"Edit profile";"login"->"Demo sign-in";else->"Create a demo profile"})
            Note(stringResource(R.string.use_a_nickname_this_device_has_one_shared_d))
            OutlinedTextField(value,{value=it.take(32)},modifier=Modifier.fillMaxWidth(),label={Text(stringResource(R.string.display_name))},singleLine=true)
            Action(if(page=="edit")"Save name" else "Continue",value.trim().isNotBlank()){
                j.name=value.trim();j.save()
                go(when(page){"edit"->"Me";"login"->"code";else->"intro"})
            }
        }
        "code" -> {
            Title(stringResource(R.string.try_a_demo_code))
            Note(stringResource(R.string.enter_123456_no_message_has_been_sent))
            var code by rememberSaveable {mutableStateOf("")}
            OutlinedTextField(code,{code=it.filter(Char::isDigit).take(6)},singleLine=true,label={Text(stringResource(R.string.six_digits))},isError=code.length==6&&code!="123456")
            if(code.length==6&&code!="123456") Note(stringResource(R.string.use_the_sample_code_123456))
            Action(stringResource(R.string.enter_preview),code=="123456"){start(j.name)}
        }
        "intro" -> {
            Title(stringResource(R.string.your_first_check))
            Text(stringResource(R.string.choose_a_place_take_three_views_or_use_samp))
            Note(stringResource(R.string.if_a_task_is_out_of_reach_skip_it_if_you_re))
            Action(stringResource(R.string.choose_my_display)){go("access")}
            Alt(stringResource(R.string.go_to_home)){start(j.name.ifBlank {"Explorer"})}
        }
        "Me" -> {
            Title(j.name)
            Note("Local contributor  ·  Level "+(1+j.verified/5))
            Item(stringResource(R.string.edit_profile),"Display name",Icons.Default.Person){go("edit")}
            Item(stringResource(R.string.accessibility_and_display),j.appearance,Icons.Default.Settings){go("access")}
            Panel {
                Toggle(stringResource(R.string.show_in_app_alerts),j.alerts){j.alerts=it;j.save()}
                Toggle(stringResource(R.string.nearby_toggle),j.nearby){j.nearby=it;j.save()}
                Toggle(stringResource(R.string.simulate_offline),j.offline){j.offline=it;j.save()}
            }
            Item(stringResource(R.string.privacy_and_data),"Manage local history",Icons.Default.Lock){go("privacy")}
            Item(stringResource(R.string.help),"How this demo works",Icons.Default.Info){go("help")}
            Alt(stringResource(R.string.leave_demo)){j.signed=false;j.save();go("welcome")}
        }
        "access" -> {
            Title(stringResource(R.string.choose_your_display))
            Note(stringResource(R.string.applies_immediately_system_text_size_is_res))
            val captions=listOf("Warm paper and ink","Black text on white","Slate with text labels","Muted green tones","Larger text on warm paper","Warm text on charcoal")
            modes.forEachIndexed {i,m->
                Item(m, captions[i]+if(m==j.appearance)" • Selected" else "",if(m==j.appearance)Icons.Default.CheckCircle else Icons.Default.Settings){j.appearance=m;j.save()}
            }
            Action(stringResource(R.string.done)){if(j.signed)tab("Me") else start(j.name.ifBlank {"Explorer"})}
        }
        "help" -> {
            Title(stringResource(R.string.how_to_try_checkpoint))
            Text(stringResource(R.string.choose_check_confirm_a_place_and_use_sample))
            Text(stringResource(R.string.pick_a_simulated_decision_a_retake_keeps_th))
            Note(stringResource(R.string.all_places_distances_review_outcomes_and_po))
        }
        "privacy" -> {
            Title(stringResource(R.string.local_data))
            Text(stringResource(R.string.your_nickname_places_photos_and_answers_are))
            Note(stringResource(R.string.leaving_the_demo_keeps_this_history_clear_i))
            var confirm by rememberSaveable {mutableStateOf(false)}
            Alt(stringResource(R.string.clear_demo_data)){confirm=true}
            if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text(stringResource(R.string.delete_all_local_checks))},text={Text(stringResource(R.string.this_removes_your_demo_profile_photos_draft))},
                confirmButton={TextButton(onClick={j.clear();id="";go("welcome")}){Text(stringResource(R.string.delete_data))}},
                dismissButton={TextButton(onClick={confirm=false}){Text(stringResource(R.string.cancel))}})
        }
    }
}
@Composable fun Flow.Impact(){
    val count=j.verified
    when(page){
        "Impact" -> ImpactOverview()
        "wallet" -> RewardWallet()
        "badge" -> {
            Title(stringResource(R.string.milestones))
            listOf(1 to "First Check",5 to "Explorer",20 to "Campus Champion").forEach { (goal,name)->
                Panel {Label(name);Note(if(count>=goal)"Unlocked" else "$count of $goal verified checks")
                    LinearProgressIndicator(progress={minOf(count.toFloat()/goal,1f)},modifier=Modifier.fillMaxWidth())}
            }
            Label(stringResource(R.string.participation_preview))
            Text(j.name+"  ·  "+count+" verified demo checks")
            Note(stringResource(R.string.no_nss_credit_or_certificate_has_been_issue))
        }
        "rank" -> {
            Title(stringResource(R.string.campus_leaderboard))
            Note(stringResource(R.string.example_names_and_verified_visits_your_prof))
            (listOf("Mira" to 8,"Sam" to 4,"Ari" to 2)+("You" to count)).sortedByDescending{it.second}.forEachIndexed{i,r->
                Panel {Label((i+1).toString()+"   "+r.first);Note(r.second.toString()+" verified")}
            }
        }
    }
}
