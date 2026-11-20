package com.galaxy.navi

import android.app.*
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.*

data class ProxyDlgRefs(
    val dlg: Dialog, val statusTv: TextView, val radarTab: TextView, val vipTab: TextView,
    val spinner: Spinner, val countryEt: EditText, val autoBtn: TextView, val scanBtn: TextView,
    val rotateBtn: TextView, val disconnectBtn: TextView, val manualEt: EditText, val manualBtn: TextView,
    val listView: ListView, val countries: List<Pair<String, String>>
)

object ProxyDialogViews {
    val COUNTRIES = listOf(
        "Todos (Global)" to "all", "
