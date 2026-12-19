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


import android.webkit.*
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONArray
import org.json.JSONObject

@Composable fun Flow.GeographicMap(){
    val ctx=LocalContext.current
    val reports=j.reports().filter {it.point()!=null}
    var streets by remember {mutableStateOf(false)}
    val points=JSONArray()
    reports.forEach {v->
        val pt=v.point()!!
        points.put(JSONArray().put(pt.latitude).put(pt.longitude))
    }
    Label(stringResource(R.string.place_map))
    if(reports.isEmpty())Note(stringResource(R.string.first_geotag))
    key(points.toString(),streets){
        val html=remember {
            fun asset(s:String)=ctx.assets.open("leaflet/"+s).bufferedReader().use {it.readText()}
            asset("map.html").replace("/*CSS*/",asset("leaflet.css")).replace("/*JS*/",asset("leaflet.js"))
                .replace("/*POINTS*/",points.toString()).replace("/*TILES*/",streets.toString())
        }
        AndroidView(factory={context->
            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled=true
                    allowFileAccess=false
                    allowContentAccess=false
                    setGeolocationEnabled(false)
                    userAgentString+=" CheckpointContributor/1.0 (Android accessibility map)"
                }
                webViewClient=object: WebViewClient(){
                    override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest):Boolean{
                        val u=request.url
                        if(u.scheme=="checkpoint")u.lastPathSegment?.toIntOrNull()?.let {n->reports.getOrNull(n)?.let {choose(it.place)}}
                        else if(u.scheme=="https" && u.host in listOf("www.openstreetmap.org","leafletjs.com"))
                            runCatching {ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,u))}
                        return true
                    }
                }
                loadDataWithBaseURL("https://checkpoint.local/",html,"text/html","UTF-8",null)
            }
        },modifier=Modifier.fillMaxWidth().height(254.dp).clip(rounded).border(2.dp,MaterialTheme.colorScheme.outline,rounded),
        onRelease={it.destroy()},update={})
    }
    reports.forEachIndexed {i,v->
        Item("${i+1}. "+v.place,reviewCount(j.visits.count {it.parent==v.id && it.stage!=Stage.DRAFT})){choose(v.place)}
    }
    Toggle(stringResource(R.string.show_streets),streets){streets=it}
    Note(stringResource(R.string.map_privacy))
}

