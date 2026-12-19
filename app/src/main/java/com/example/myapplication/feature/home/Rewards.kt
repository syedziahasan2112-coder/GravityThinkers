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


const val CHECK_POINTS = 50
const val VOUCHER_COST = 100

data class RewardTotals(val verified: Int, val priorSpend: Int, val vouchers: Int) {
    val earned = verified * CHECK_POINTS
    val redeemed = priorSpend + vouchers * VOUCHER_COST
    val available = earned - redeemed
    val canRedeem = available >= VOUCHER_COST
}

@Composable private fun Totals(j: Journal) {
    val line = MaterialTheme.colorScheme.outline
    Surface(Modifier.fillMaxWidth().printShadow(line), shape=rounded, color=Color(0xFFBBDED5),
        contentColor=ink, border=BorderStroke(2.dp,line)) {
        Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Tag(stringResource(R.string.impact_demo))
            Text(stringResource(R.string.impact_headline,j.balance), fontSize=32.sp,
                lineHeight=38.sp, fontWeight=FontWeight.Bold)
            HorizontalDivider(color=ink)
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                listOf(R.string.impact_earned to j.earned, R.string.impact_redeemed to j.redeemed).forEach { (title, amount) ->
                    Column(Modifier.weight(1f).semantics(mergeDescendants=true){}) {
                        Text(stringResource(title))
                        Text(stringResource(R.string.impact_points,amount),fontWeight=FontWeight.Bold,fontSize=20.sp)
                    }
                }
            }
        }
    }
}

@Composable fun Flow.ImpactOverview() {
    Title(stringResource(R.string.your_impact))
    Totals(j)
    Action(stringResource(R.string.impact_manage)){go("wallet")}
    Note(stringResource(if(j.verified>0) R.string.impact_thanks else R.string.impact_guide))
    Label(stringResource(R.string.impact_history))
    Note(stringResource(R.string.impact_total,j.verified,j.visits.count {it.stage==Stage.PENDING}))
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val filters = listOf(R.string.impact_all,R.string.impact_verified_filter,R.string.impact_pending_filter,R.string.impact_draft_filter)
    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        filters.forEachIndexed { i, label ->
            FilterChip(selected=filter==i,onClick={filter=i},label={Text(stringResource(label))})
        }
    }
    val rows=j.visits.filter {
        when(filter) {
            1 -> it.stage==Stage.VERIFIED
            2 -> it.stage==Stage.PENDING
            3 -> it.stage==Stage.DRAFT
            else -> true
        }
    }.sortedByDescending { it.date }
    if(rows.isEmpty()) Note(stringResource(R.string.impact_empty))
    if(j.visits.isEmpty()) Action(stringResource(R.string.check_a_place)){startCamera()}
    rows.forEach { visit ->
        val outcome=when(visit.stage) {
            Stage.VERIFIED -> stringResource(R.string.impact_verified,CHECK_POINTS)
            Stage.PENDING -> stringResource(R.string.impact_pending)
            Stage.RETAKE -> stringResource(R.string.impact_retake)
            Stage.UNCERTAIN -> stringResource(R.string.impact_uncertain)
            Stage.DRAFT -> stringResource(R.string.impact_draft)
            Stage.QUEUED -> stringResource(R.string.impact_offline)
        }
        val type=stringResource(if(visit.isRating) R.string.impact_review else R.string.impact_report)
        Item(visit.place.ifBlank {type},stringResource(R.string.impact_status,type,day(visit.date))+"\n"+outcome,
            if(visit.stage==Stage.VERIFIED) Icons.Default.CheckCircle else Icons.Default.Place){open(visit)}
    }
    Label(stringResource(R.string.impact_menu))
    Item(stringResource(R.string.badges_and_milestones),"",Icons.Default.CheckCircle){go("badge")}
    Item(stringResource(R.string.campus_leaderboard),"",Icons.Default.Person){go("rank")}
}

@Composable fun Flow.ReviewFeedback(v:Visit) {
    Label(stringResource(R.string.impact_feedback))
    val reviews=j.visits.filter {it.parent==v.id && it.stage in listOf(Stage.PENDING,Stage.VERIFIED,Stage.UNCERTAIN)}
    if(reviews.isEmpty()) Note(stringResource(R.string.impact_unrated))
    reviews.forEach { review ->
        Text(stringResource(R.string.impact_status,review.rating,review.stage.label),fontWeight=FontWeight.Bold)
        Comparison(review)
        if(review.findings.isNotBlank()){
            Label(stringResource(R.string.impact_notes))
            Text(review.findings)
        }
    }
}

private data class RewardEntry(val time:Long,val visit:Visit?=null)

@Composable fun Flow.RewardWallet() {
    var confirm by rememberSaveable {mutableStateOf(false)}
    var receipt by rememberSaveable {mutableStateOf(false)}
    Title(stringResource(R.string.impact_wallet))
    Totals(j)
    Note(stringResource(R.string.impact_info,CHECK_POINTS))
    Panel {
        Label(stringResource(R.string.impact_voucher))
        Text(stringResource(R.string.impact_worth,VOUCHER_COST))
        Action(stringResource(R.string.impact_redeem),j.totals.canRedeem){confirm=true}
        if(receipt) Text(stringResource(R.string.impact_done,j.balance),
            Modifier.semantics {liveRegion=LiveRegionMode.Polite},fontWeight=FontWeight.Bold)
        if(!j.totals.canRedeem) Note(stringResource(R.string.impact_short,VOUCHER_COST-j.balance))
    }
    if(confirm) AlertDialog(onDismissRequest={confirm=false},
        title={Text(stringResource(R.string.impact_confirm,VOUCHER_COST))},
        text={Text(stringResource(R.string.impact_confirm_body,j.balance-VOUCHER_COST))},
        confirmButton={TextButton(onClick={if(confirm) {confirm=false;receipt=j.redeemVoucher()}}){
            Text(stringResource(R.string.impact_confirm_action))}},
        dismissButton={TextButton(onClick={confirm=false}){Text(stringResource(R.string.cancel))}})
    Label(stringResource(R.string.impact_activity))
    val entries=j.visits.filter {it.stage==Stage.VERIFIED}.map {RewardEntry(it.verifiedAt,it)} +
        j.redemptions.map {RewardEntry(it)}
    if(entries.isEmpty() && j.redeemed==0) Note(stringResource(R.string.impact_none,CHECK_POINTS))
    entries.sortedByDescending {it.time}.forEach { entry ->
        val v=entry.visit
        Panel {
            Tag(if(v==null) stringResource(R.string.impact_minus,VOUCHER_COST) else stringResource(R.string.impact_plus,CHECK_POINTS))
            Text(if(v==null) stringResource(R.string.impact_voucher) else stringResource(R.string.impact_earnings,v.place),
                fontWeight=FontWeight.Bold)
            Note(if(entry.time>0) java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT).format(java.util.Date(entry.time))
                else stringResource(R.string.impact_earlier,day(requireNotNull(v).date)))
        }
    }
    if(j.totals.priorSpend>0) Panel {
        Tag(stringResource(R.string.impact_minus,j.totals.priorSpend))
        Note(stringResource(R.string.impact_previous))
    }
    Alt(stringResource(R.string.impact_close)){tab("Impact")}
}
