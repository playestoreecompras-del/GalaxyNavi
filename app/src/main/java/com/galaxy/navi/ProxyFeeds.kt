package com.galaxy.navi

object ProxyFeeds {
    fun urls(code: String) = if (code == "all") listOf(
        "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies_anonymous/http.txt",
        "https://cdn.jsdelivr.net/gh/proxifly/free-proxy-list@main/proxies/protocols/http/data.txt",
        "https://api.proxyscrape.com/v4/free-proxy-list/get?request=display_proxies&protocol=http&proxy_format=ipport&format=text",
        "https://raw.githubusercontent.com/iplocate/free-proxy-list/main/protocols/http.txt"
    ) else listOf(
        "https://cdn.jsdelivr.net/gh/proxifly/free-proxy-list@main/proxies/countries/$code/data.txt",
        "https://api.proxyscrape.com/v4/free-proxy-list/get?request=display_proxies&protocol=http&proxy_format=ipport&format=text&country=$code",
        "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=http&timeout=5000&country=$code&ssl=yes&anonymity=all"
    )
}
