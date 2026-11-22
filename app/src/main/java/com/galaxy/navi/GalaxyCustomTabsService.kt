package com.galaxy.navi

import android.net.Uri
import android.os.Bundle
import androidx.browser.customtabs.*

class GalaxyCustomTabsService : CustomTabsService() {
    override fun warmup(flags: Long) = true
    override fun newSession(st: CustomTabsSessionToken) = true
    override fun mayLaunchUrl(st: CustomTabsSessionToken, u: Uri?, ex: Bundle?, b: List<Bundle>?) = true
    override fun extraCommand(cmd: String, args: Bundle?): Bundle? = null
    override fun updateVisuals(st: CustomTabsSessionToken, b: Bundle?) = false
    override fun requestPostMessageChannel(st: CustomTabsSessionToken, orig: Uri) = true
    override fun postMessage(st: CustomTabsSessionToken, msg: String, ex: Bundle?) = RESULT_SUCCESS
    override fun validateRelationship(st: CustomTabsSessionToken, rel: Int, orig: Uri, ex: Bundle?) = true
    override fun receiveFile(st: CustomTabsSessionToken, u: Uri, purp: Int, ex: Bundle?) = false
}
