package com.example.myapplication.feature.home

import android.content.Context
import androidx.compose.runtime.*
import org.json.*
import java.io.File
import java.util.UUID

enum class Stage(val label: String) {
    DRAFT("Draft"), QUEUED("Saved offline"), PENDING("Under review"),
    RETAKE("Retake needed"), VERIFIED("Verified"), UNCERTAIN("Inconclusive")
}

data class Visit(
    val place: String,
    val id: String = UUID.randomUUID().toString(),
    val photos: List<String> = emptyList(),
    val answers: List<String> = List(4) { "" },
    val slope: String = "",
    val stage: Stage = Stage.DRAFT,
    val date: Long = System.currentTimeMillis(),
    val location: String = "",
    val problem: String = "",
    val findings: String = "",
    val replaceSecond: Boolean = false,
    val parent: String = "",
    val rating: String = "",
    val areaTags: String = "",
    val geo: String = "",
    val genuineness: Int = -1,
    val comparedAnswers: List<String> = emptyList(),
    val verifiedAt: Long = 0L
) {
    val isRating get() = parent.isNotBlank()
    val enoughPhotos get() = !replaceSecond && photos.size in 5..10 && photos.all { it.endsWith(".jpg") }
    val detailsReady get() = keyOf(place).isNotBlank() && location.isNotBlank() && coordinates()!=null
    val observationsReady get() = findings.isNotBlank() &&
        (isRating || (problem.isNotBlank() && areaTags.isNotBlank()))
    val ratingReady get() = isRating && rating.isNotBlank() && observationsReady &&
        genuineness in 0..5 && answers.size==4 && answers.none {it.isBlank()}
    val complete get() = enoughPhotos && detailsReady && observationsReady &&
        answers.none { it.isBlank() } && slope.isNotBlank()
    val next get() = when {
        isRating -> "rate"
        !enoughPhotos -> "camera"
        !detailsReady -> "details"
        !observationsReady -> "observations"
        answers.contains("") -> "ask" + answers.indexOf("")
        slope.isBlank() -> "slope"
        else -> "review"
    }
    fun json() = JSONObject().put("id",id).put("place",place).put("photos",JSONArray(photos))
        .put("answers",JSONArray(answers)).put("slope",slope).put("stage",stage.name).put("date",date)
        .put("location",location).put("problem",problem).put("findings",findings).put("replaceSecond",replaceSecond)
        .put("parent",parent).put("rating",rating).put("tags",areaTags).put("geo",geo).put("genuine",genuineness).put("compared",JSONArray(comparedAnswers)).put("verifiedAt",verifiedAt)
}

fun <T> List<T>.changed(index: Int, value: T) = toMutableList().apply { set(index,value) }.toList()

class Journal(context: Context) {
    private val prefs = context.getSharedPreferences("contributor_v1", Context.MODE_PRIVATE)
    val folder = File(context.noBackupFilesDir,"visits").apply { mkdirs() }
    val practice=mutableStateMapOf<String,PracticeAnswer>()
    var currentExample by mutableStateOf(prefs.getString("practice_current","").orEmpty())
    val visits = mutableStateListOf<Visit>()
    val places = mutableStateListOf<String>()
    var name by mutableStateOf(prefs.getString("name","") ?: "")
    var appearance by mutableStateOf(prefs.getString("appearance","Clear") ?: "Clear")
    var offline by mutableStateOf(prefs.getBoolean("offline",false))
    var nearby by mutableStateOf(prefs.getBoolean("nearby",false))
    var alerts by mutableStateOf(prefs.getBoolean("alerts",true))
    var signed by mutableStateOf(prefs.getBoolean("signed",false))
    private var previousSpend=prefs.getInt("redeemed",0)
    val redemptions=mutableStateListOf<Long>()
    val totals get()=RewardTotals(verified,previousSpend,redemptions.size)
    val redeemed get()=totals.redeemed
    val earned get()=totals.earned
    val verified get() = visits.count { it.stage == Stage.VERIFIED }
    val balance get() = totals.available
    init {
        val times=JSONArray(prefs.getString("voucher_times","[]"))
        for(i in 0 until times.length())redemptions.add(times.getLong(i))
        val exercises=JSONObject(prefs.getString("practice_records","{}")?:"{}")
        for(key in exercises.keys()){
            val item=exercises.getJSONObject(key)
            val answer=PracticeAnswer(item.optInt("choice",-1),item.optString("note"))
            practice[key]=answer.copy(saved=item.optBoolean("saved") && answer.valid)
        }
        val rows = JSONArray(prefs.getString("visits","[]"))
        for(i in 0 until rows.length()) {
            val row = rows.getJSONObject(i)
            fun items(key: String) = row.getJSONArray(key).let { a -> List(a.length()) { a.getString(it) } }
            visits.add(Visit(row.getString("place"),row.getString("id"),items("photos").filter {
                row.getString("stage")!="DRAFT" || (it.endsWith(".jpg") && File(folder,it).isFile)
            },
                items("answers"),row.getString("slope"),Stage.valueOf(row.getString("stage")),row.getLong("date"),
                row.optString("location"),row.optString("problem"),row.optString("findings"),row.optBoolean("replaceSecond"),
                row.optString("parent"),row.optString("rating"),row.optString("tags"),row.optString("geo",row.optString("location").takeIf {it.contains("±")}.orEmpty()),
                row.optInt("genuine",-1),if(row.has("compared"))items("compared") else emptyList(),row.optLong("verifiedAt",0L)))
        }
        places.addAll(prefs.getStringSet("places",emptySet()).orEmpty().sorted())
    }
    fun save() {
        prefs.edit().putString("visits",JSONArray(visits.map { it.json() }).toString())
            .putStringSet("places",places.toSet()).putString("name",name).putBoolean("signed",signed)
            .putString("appearance",appearance).putBoolean("alerts",alerts).putBoolean("nearby",nearby)
            .putBoolean("offline",offline).putInt("redeemed",previousSpend)
            .putString("voucher_times",JSONArray(redemptions).toString()).apply()
    }
    fun redeemVoucher():Boolean {
        if(!totals.canRedeem)return false
        redemptions.add(System.currentTimeMillis())
        save()
        return true
    }
    fun savePractice(){
        val rows=JSONObject()
        practice.forEach { (key,value) ->
            rows.put(key,JSONObject().put("choice",value.choice).put("note",value.note).put("saved",value.saved))
        }
        prefs.edit().putString("practice_records",rows.toString()).putString("practice_current",currentExample).apply()
    }
    fun update(v: Visit) {
        val i = visits.indexOfFirst { it.id == v.id }
        if(i < 0) visits.add(0,v) else {
            (visits[i].photos - v.photos.toSet()).filter { it.endsWith(".jpg") }.forEach { File(folder,it).delete() }
            visits[i] = v
        }
        save()
    }
    fun discard(v: Visit) {
        visits.removeAll { it.id == v.id }
        save()
        v.photos.filter { it.endsWith(".jpg") }.forEach { File(folder,it).delete() }
    }
    fun clear() {
        folder.listFiles()?.filter { it.extension == "jpg" }?.forEach { it.delete() }
        practice.clear();currentExample="";savePractice()
        visits.clear(); places.clear(); name = ""; signed = false; alerts = true; nearby=false
        previousSpend=0;redemptions.clear(); offline = false; appearance = "Clear"; save()
    }
}
