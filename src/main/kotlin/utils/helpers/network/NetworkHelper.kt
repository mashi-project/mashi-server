package com.mashiverse.utils.helpers.network

fun String.formatUrl() = this.replace("ipfs://", "https://round-peach-hippopotamus.myfilebase.com/ipfs/")
    .replace("https://ipfs.io/", "https://round-peach-hippopotamus.myfilebase.com/")