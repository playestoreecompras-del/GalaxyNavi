package com.galaxy.navi

import android.net.Uri
import android.os.Bundle
import androidx.browser.customtabs.*

class GalaxyCustomTabsService : CustomTabsService() {
    override fun warmup(flags: Long) = true
    override fun newSession(t: CustomTabsSessionToken) = true
    override fun mayLaunchUrl(t: CustomTabsSessionToken, u: Uri?, e: Bundle?, l: List<Bundle>?) = true
    override fun extraCommand(c: String, a: Bundle?): Bundle? = null
    override fun updateVisuals(t: CustomTabsSessionToken, b: Bundle?) = false
    override fun requestPostMessageChannel(t: CustomTabsSessionToken, o: Uri) = false
    override fun postMessage(t: CustomTabsSessionToken, m: String, e: Bundle?) = RESULT_FAILURE_DISALLOWED
    override fun validateRelationship(t: CustomTabsSessionToken, r: Int, o: Uri, e: Bundle?) = false
    override fun receiveFile(t: CustomTabsSessionToken, u: Uri, p: Int, e: Bundle?) = false
}
