package com.harshit.dynamicisland.feature.live

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.harshit.dynamicisland.engine.LiveActivityPayload
import com.harshit.dynamicisland.engine.NotificationActionChip
import com.harshit.dynamicisland.feature.common.ImageUtils

object LiveActivityExtractor {

    const val MAPS_PACKAGE = "com.google.android.apps.maps"

    private val CLOCK_PACKAGES = setOf(
        "com.google.android.deskclock",
        "com.android.deskclock",
        "com.sec.android.app.clockpackage",
        "com.oneplus.deskclock",
        "com.coloros.alarmclock",
        "com.oplus.alarmclock",
        "com.vivo.timer",
        "com.bbk.timer",
        "com.motorola.timeweatherwidget",
        "com.nothing.clock"
    )

    private val DELIVERY_RIDE_PACKAGES = setOf(
        "in.swiggy.android",
        "com.application.zomato",
        "com.ubercab",
        "com.ubercab.eats",
        "com.olacabs.customer",
        "com.rapido.passenger",
        "com.dd.doordash",
        "com.deliveroo.orderapp",
        "me.lyft.android",
        "ee.mtakso.client",
        "com.grabtaxi.passenger",
        "com.gojek.app",
        "com.global.foodpanda.android",
        "com.glovo",
        "com.instacart.client",
        "com.grofers.customerapp",
        "in.zepto.app",
        "com.bigbasket.mobileapp",
        "in.dmart",
        "com.dunzo.user",
        "com.phonepe.pincode",
        "in.amazon.mShop.android.shopping",
        "com.flipkart.android",
        "com.myntra.android",
        "com.meesho.supply",
        "com.fsn.nykaa",
        "com.ril.ajio",
        "com.dominos",
        "com.porter.android",
        "com.delhivery.courier",
        "com.bluedart.android",
        "in.inDrive",
        "in.juspay.nammayatri",
        "com.blusmart.user",
        "cris.org.in.prs.ima",
        "com.ixigo",
        "com.makemytrip",
        "in.redbus.android"
    )

    private val EXCLUDED_PACKAGE_KEYWORDS = listOf(
        "whatsapp", "telegram", "instagram", "snapchat", "discord", "slack", "teams",
        "messaging", "mms", "dialer", "telecom", "android.systemui", "providers.downloads",
        "vending", "chrome", "browser", "spotify", "youtube", "music", "camera", "gallery",
        "vpn", "wireguard", "openvpn"
    )

    private val LIVE_TRACKING_KEYWORDS = listOf(
        "order", "deliver", "delivery", "arriving", "arrived", "out for", "picked up",
        "preparing", "packing", "packed", "confirmed", "courier", "shipment", "dispatched",
        "dispatch", "tracking", "track", "on the way", "en route", "driver", "captain",
        "rider", "valet", "partner", "pickup", "pick-up", "drop", "trip", "ride",
        "cab", "auto", "eta", "away", "doorstep", "reached", "gate", "boarding",
        "platform", "pnr", "flight", "train", "station", "otp to share", "pin:"
    )

    private val DOWNLOAD_NOISE_KEYWORDS = listOf(
        "downloading", "uploading", "backing up", "backup in progress", "finishing backup",
        "sending ", "receiving ", "checking for new messages", "restoring media",
        "syncing",
        "upload failed",
        "failed to upload",
        "download failed",
        "failed to send",
        "couldn't upload",
        "couldn't send",
        "upload paused",
        "download paused", "exporting", "installing",
        "updating", "vpn connected", "usb charging", "screenshot", "screen recording"
    )

    enum class TransferDirection { NONE, UPLOAD, DOWNLOAD }

    enum class DeliveryStage(val stepIndex: Int, val totalSteps: Int, val shortLabel: String, val defaultProgress: Float) {
        CONFIRMED(0, 4, "Confirmed", 0.18f),
        PREPARING(1, 4, "Preparing", 0.42f),
        PICKED_UP(2, 4, "On the way", 0.72f),
        ARRIVING(3, 4, "Arriving", 0.94f)
    }

    private val TRANSFER_NOISE_PHRASES = listOf(
        "checking for new messages",
        "backing up",
        "backup in progress",
        "preparing backup",
        "finishing backup",
        "looking for backups",
        "looking for ",
        "restoring media",
        "finished downloading",
        "finished uploading",
        "download complete",
        "download completed",
        "upload complete",
        "upload completed",
        "transfer complete",
        "sent successfully",
        "usb charging",
        "charging this device",
        "vpn connected",
        "screenshot",
        "screen recording",
        "syncing",
        "upload failed",
        "failed to upload",
        "download failed",
        "failed to send",
        "couldn't upload",
        "couldn't send",
        "upload paused",
        "download paused"
    )

    private val UPLOAD_TRANSFER_PHRASES = listOf(
        "sending media",
        "sending photo",
        "sending photos",
        "sending image",
        "sending images",
        "sending video",
        "sending videos",
        "sending audio",
        "sending voice",
        "sending file",
        "sending files",
        "sending document",
        "sending documents",
        "sending sticker",
        "sending gif",
        "sending...",
        "uploading",
        "media upload",
        "story upload",
        "reel upload",
        "message sending"
    )

    private val DOWNLOAD_TRANSFER_PHRASES = listOf(
        "downloading",
        "receiving ",
        "media download"
    )

    private val SYSTEM_NOISY_TRANSFER_PACKAGES = setOf(
        "android",
        "com.android.systemui",
        "com.vivo.daemonservice",
        "com.iqoo.powersaving",
        "com.samsung.android.lool",
        "com.miui.powerkeeper",
        "com.oplus.battery",
        "com.android.shell"
    )

    private val PERCENT_REGEX = Regex("""\b(\d{1,3})\s*%""")
    private val PAREN_PERCENT_CLEAN_REGEX = Regex("""\s*\(\s*\d{1,3}\s*%\s*\)""")
    private val ARRIVING_SOON_MIN_REGEX = Regex("""\b[12]\s*min""")

    private val ETA_REGEX = Regex("""\b(\d+\s*(?:hr|hrs|h|min|mins|m|sec|s|km|kms))\b""", RegexOption.IGNORE_CASE)
    private val TIME_ARRIVAL_REGEX = Regex("""\b(?:by|at|around|eta)\s+(\d{1,2}:\d{2}\s*(?:am|pm)?)\b""", RegexOption.IGNORE_CASE)
    private val LOCATION_REGEX = Regex(
        """\b(?:at|near|to|towards|from|via|onto|drop at|pickup at)\s+([A-Z0-9][A-Za-z0-9\s,'-]{2,26})"""
    )

    /**
     * Pure JVM-testable classifier distinguishing genuine active media/file transfers
     * (sending video/photos/docs or active downloads) from backup/sync/completion noise.
     */
    fun classifyActiveTransfer(
        pkg: String,
        category: String,
        flags: Int,
        maxProgress: Int,
        curProgress: Int,
        isIndeterminate: Boolean,
        hasMessagingStyle: Boolean,
        title: String,
        text: String,
        subText: String = "",
        bigText: String = ""
    ): TransferDirection {
        if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0) return TransferDirection.NONE
        val lowerPkg = pkg.lowercase()
        if (lowerPkg in SYSTEM_NOISY_TRANSFER_PACKAGES || lowerPkg == MAPS_PACKAGE || lowerPkg in CLOCK_PACKAGES || lowerPkg in DELIVERY_RIDE_PACKAGES) {
            return TransferDirection.NONE
        }
        if (category == Notification.CATEGORY_CALL || category == Notification.CATEGORY_ALARM) {
            return TransferDirection.NONE
        }
        val combined = "$title $text $subText $bigText".trim()

        val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0
        val hasProgressBar = maxProgress > 0 || isIndeterminate
        if ((hasMessagingStyle || category == Notification.CATEGORY_MESSAGE) && !hasProgressBar) {
            return TransferDirection.NONE
        }
        if (maxProgress > 0 && curProgress >= maxProgress && !isIndeterminate) {
            return TransferDirection.NONE
        }

        val lower = combined.lowercase()
        if (TRANSFER_NOISE_PHRASES.any { lower.contains(it) }) return TransferDirection.NONE

        val hasTransferSignal = isOngoing || hasProgressBar || category == Notification.CATEGORY_PROGRESS
        if (!hasTransferSignal) return TransferDirection.NONE
        if (UPLOAD_TRANSFER_PHRASES.any { lower.contains(it) }) return TransferDirection.UPLOAD
        if (lower.contains("sending message") && (hasProgressBar || isOngoing)) return TransferDirection.UPLOAD
        if (DOWNLOAD_TRANSFER_PHRASES.any { lower.contains(it) }) return TransferDirection.DOWNLOAD

        val isProgressCategory = category == Notification.CATEGORY_PROGRESS
        if (hasProgressBar && (isProgressCategory || isOngoing || lower.contains("upload") || lower.contains("download"))) {
            if (LIVE_TRACKING_KEYWORDS.any { lower.contains(it) }) return TransferDirection.NONE
            if (lower.contains("upload") || lower.contains("sending")) return TransferDirection.UPLOAD
            if (isProgressCategory || lower.contains("download") || lower.contains("%") ||
                lower.contains("mb/s") || lower.contains("kb/s") || lower.contains("remaining")
            ) {
                return TransferDirection.DOWNLOAD
            }
        }
        return TransferDirection.NONE
    }

    fun isSupportedOngoing(sbn: StatusBarNotification): Boolean {
        val notification = sbn.notification ?: return false
        val pkg = sbn.packageName ?: return false
        val extras = notification.extras ?: return false
        val flags = notification.flags
        val cat = notification.category ?: ""

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim() ?: ""
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim() ?: ""
        val maxProgress = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val curProgress = extras.getInt(Notification.EXTRA_PROGRESS, 0)
        val isIndeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        val hasMessagingStyle = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification) != null

        if (classifyActiveTransfer(
                pkg = pkg,
                category = cat,
                flags = flags,
                maxProgress = maxProgress,
                curProgress = curProgress,
                isIndeterminate = isIndeterminate,
                hasMessagingStyle = hasMessagingStyle,
                title = title,
                text = text,
                subText = subText,
                bigText = bigText
            ) != TransferDirection.NONE
        ) {
            return true
        }

        val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0
        if (!isOngoing) return false
        if (pkg == MAPS_PACKAGE || pkg in CLOCK_PACKAGES || pkg in DELIVERY_RIDE_PACKAGES) return true

        if (cat == Notification.CATEGORY_MESSAGE || cat == Notification.CATEGORY_CALL ||
            cat == Notification.CATEGORY_ALARM || cat == Notification.CATEGORY_SOCIAL
        ) {
            return false
        }
        return isPredictiveLiveTrackingCandidate(
            pkg = pkg,
            category = cat,
            hasProgressBar = maxProgress > 0,
            title = title,
            text = text,
            subText = subText,
            bigText = bigText
        )
    }

    /**
     * Pure JVM-testable heuristic predicting live order, food, grocery, cab, courier, or transit tracking
     * across both current and future unknown apps without hardcoded package dependencies.
     */
    fun isPredictiveLiveTrackingCandidate(
        pkg: String,
        category: String,
        hasProgressBar: Boolean,
        title: String,
        text: String,
        subText: String = "",
        bigText: String = ""
    ): Boolean {
        val lowerPkg = pkg.lowercase()
        if (lowerPkg in DELIVERY_RIDE_PACKAGES || lowerPkg == MAPS_PACKAGE || lowerPkg in CLOCK_PACKAGES) return true
        if (EXCLUDED_PACKAGE_KEYWORDS.any { lowerPkg.contains(it) }) return false

        val combined = "$title $text $subText $bigText".trim()
        if (combined.isBlank()) return false
        val lower = combined.lowercase()
        if (DOWNLOAD_NOISE_KEYWORDS.any { lower.contains(it) }) return false

        val hasKeyword = LIVE_TRACKING_KEYWORDS.any { lower.contains(it) }
        val hasEtaOrLoc = ETA_REGEX.containsMatchIn(combined) ||
            TIME_ARRIVAL_REGEX.containsMatchIn(combined) ||
            LOCATION_REGEX.containsMatchIn(combined)
        val isTransportOrProgressCategory = category == Notification.CATEGORY_TRANSPORT ||
            category == Notification.CATEGORY_PROGRESS ||
            category == Notification.CATEGORY_NAVIGATION

        return when {
            hasKeyword && (hasEtaOrLoc || hasProgressBar || isTransportOrProgressCategory) -> true
            hasKeyword -> true
            isTransportOrProgressCategory && hasEtaOrLoc -> true
            hasProgressBar && hasEtaOrLoc -> true
            else -> false
        }
    }

    fun extract(context: Context, sbn: StatusBarNotification): LiveActivityPayload? {
        val notification = sbn.notification ?: return null
        val extras = notification.extras ?: return null
        val pkg = sbn.packageName ?: return null

        val rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: ""
        val rawText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim() ?: ""
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim() ?: ""

        val appName = ImageUtils.getAppLabel(context, pkg, fallback = "Live")

        val appIcon = ImageUtils.getAppIconBitmap(context, pkg, sizePx = 64)
        val maxProgress = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val curProgress = extras.getInt(Notification.EXTRA_PROGRESS, 0)
        val isIndeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        val hasMessagingStyle = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification) != null
        val progress = if (maxProgress > 0) {
            (curProgress.toFloat() / maxProgress.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }

        val actions = mutableListOf<NotificationActionChip>()
        notification.actions?.forEach { action ->
            if (action.actionIntent != null && !action.title.isNullOrBlank() && actions.size < 2) {
                actions.add(
                    NotificationActionChip(
                        title = action.title.toString().trim(),
                        intent = action.actionIntent
                    )
                )
            }
        }

        val transferDir = classifyActiveTransfer(
            pkg = pkg,
            category = notification.category ?: "",
            flags = notification.flags,
            maxProgress = maxProgress,
            curProgress = curProgress,
            isIndeterminate = isIndeterminate,
            hasMessagingStyle = hasMessagingStyle,
            title = rawTitle,
            text = rawText,
            subText = subText,
            bigText = bigText
        )
        if (transferDir != TransferDirection.NONE) {
            val isUpload = transferDir == TransferDirection.UPLOAD
            val regexPct = listOf(subText, rawText, bigText, rawTitle)
                .firstNotNullOfOrNull { PERCENT_REGEX.find(it)?.groupValues?.getOrNull(1)?.toIntOrNull() }
                ?.coerceIn(0, 100)
            val pct = when {
                maxProgress > 0 && !isIndeterminate -> ((curProgress * 100f) / maxProgress).toInt().coerceIn(0, 100)
                regexPct != null -> regexPct
                else -> null
            }
            val effectiveTransferProgress = pct?.let { it / 100f }
            if (pct == 100 && !isIndeterminate) return null
            val cleanText = PAREN_PERCENT_CLEAN_REGEX.replace(rawText.ifBlank { bigText }, "").trim()
            val cleanTitle = PAREN_PERCENT_CLEAN_REGEX.replace(rawTitle, "").trim()
            val titleIsGenericApp = cleanTitle.isBlank() || cleanTitle.equals(appName, ignoreCase = true)
            val primary = when {
                titleIsGenericApp -> cleanText.ifBlank { if (isUpload) "Sending media" else "Downloading" }
                else -> cleanTitle
            }
            val secondary = when {
                titleIsGenericApp -> subText.ifBlank { appName }
                else -> cleanText.ifBlank { subText.ifBlank { if (isUpload) "Sending via $appName" else "Downloading via $appName" } }
            }
            val transferAccent = when {
                isUpload && pkg.lowercase().contains("whatsapp") -> 0xFF25D366.toInt()
                isUpload && pkg == "com.instagram.android" -> 0xFFFF78AD.toInt()
                isUpload -> 0xFF34D399.toInt()
                else -> 0xFF38BDF8.toInt()
            }
            return LiveActivityPayload(
                sbnKey = sbn.key,
                packageName = pkg,
                appName = appName,
                badgeLabel = if (isUpload) "SENDING" else "DOWNLOAD",
                etaChip = pct?.let { "$it%" }.orEmpty(),
                primaryInstruction = primary,
                secondaryMeta = secondary,
                iconBitmap = appIcon,
                appIcon = appIcon,
                accentColorArgb = transferAccent,
                progress = effectiveTransferProgress,
                isMapsNavigation = false,
                isRideOrDelivery = false,
                isTransfer = true,
                isUpload = isUpload,
                actions = actions,
                contentIntent = notification.contentIntent
            )
        }

        if (rawTitle.isBlank() && rawText.isBlank() && bigText.isBlank()) return null

        var iconBitmap: Bitmap? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                iconBitmap = notification.getLargeIcon()?.loadDrawable(context)?.let {
                    ImageUtils.drawableToBitmap(it, sizePx = 128)
                }
            } catch (_: Exception) {
            }
        }
        if (iconBitmap == null) {
            @Suppress("DEPRECATION")
            val rawExtra = extras.getParcelable(Notification.EXTRA_LARGE_ICON) as? Bitmap
            iconBitmap = ImageUtils.scaleDownBitmap(rawExtra, maxSizePx = 128)
        }

        val parsed = parseDisplayStrings(
            pkg = pkg,
            appName = appName,
            title = rawTitle,
            text = rawText,
            subText = subText,
            bigText = bigText
        )
        val isRideOrDelivery = pkg != MAPS_PACKAGE && pkg !in CLOCK_PACKAGES
        val stage = if (isRideOrDelivery) inferDeliveryStage(pkg, rawTitle, rawText, "$subText $bigText") else null
        val effectiveProgress = progress ?: stage?.defaultProgress

        val defaultAccent = when {
            pkg == MAPS_PACKAGE -> 0xFF0A84FF.toInt()
            pkg in CLOCK_PACKAGES -> 0xFFFF9F0A.toInt()
            appIcon != null -> ImageUtils.getAppAccentArgb(pkg, appIcon) ?: 0xFF30D158.toInt()
            else -> ImageUtils.extractVividAccentArgb(iconBitmap) ?: 0xFF30D158.toInt()
        }

        return LiveActivityPayload(
            sbnKey = sbn.key,
            packageName = pkg,
            appName = appName,
            badgeLabel = parsed.badgeLabel,
            etaChip = parsed.etaChip,
            primaryInstruction = parsed.primaryInstruction,
            secondaryMeta = parsed.secondaryMeta,
            iconBitmap = iconBitmap,
            appIcon = appIcon,
            accentColorArgb = defaultAccent,
            progress = effectiveProgress,
            isMapsNavigation = pkg == MAPS_PACKAGE,
            isRideOrDelivery = isRideOrDelivery,
            stageIndex = stage?.stepIndex,
            totalStages = stage?.totalSteps ?: 4,
            stageLabel = stage?.shortLabel ?: "",
            actions = actions,
            contentIntent = notification.contentIntent
        )
    }

    fun inferDeliveryStage(pkg: String, title: String, text: String, subText: String): DeliveryStage? {
        val lowerPkg = pkg.lowercase()
        if (lowerPkg == MAPS_PACKAGE || lowerPkg in CLOCK_PACKAGES || EXCLUDED_PACKAGE_KEYWORDS.any { lowerPkg.contains(it) }) {
            return null
        }
        val combined = "$title $text $subText".lowercase()
        return when {
            combined.contains("reached") ||
                combined.contains("outside") ||
                combined.contains("doorstep") ||
                combined.contains("at pickup") ||
                combined.contains("arriving now") ||
                combined.contains("arriving soon") ||
                ARRIVING_SOON_MIN_REGEX.containsMatchIn(combined) -> DeliveryStage.ARRIVING

            combined.contains("on the way") ||
                combined.contains("out for delivery") ||
                combined.contains("out for") ||
                combined.contains("picked up") ||
                combined.contains("en route") ||
                combined.contains("riding") ||
                combined.contains("in transit") ||
                combined.contains("heading to") -> DeliveryStage.PICKED_UP

            combined.contains("arriving") -> DeliveryStage.ARRIVING

            combined.contains("confirmed") ||
                combined.contains("placed") ||
                combined.contains("looking") ||
                combined.contains("finding") ||
                combined.contains("searching") -> DeliveryStage.CONFIRMED

            combined.contains("preparing") ||
                combined.contains("packing") ||
                combined.contains("packed") ||
                combined.contains("cooking") ||
                combined.contains("assigned") ||
                combined.contains("dispatched") -> DeliveryStage.PREPARING

            else -> DeliveryStage.PREPARING
        }
    }

    data class ParsedLiveText(
        val badgeLabel: String,
        val etaChip: String,
        val primaryInstruction: String,
        val secondaryMeta: String
    )

    fun parseDisplayStrings(
        pkg: String,
        appName: String,
        title: String,
        text: String,
        subText: String,
        bigText: String = ""
    ): ParsedLiveText {
        val badge = when {
            pkg == MAPS_PACKAGE -> "MAPS"
            pkg in CLOCK_PACKAGES -> "TIMER"
            else -> appName.uppercase().take(8)
        }

        val etaSource = listOf(subText, text, bigText, title).firstOrNull { it.isNotBlank() } ?: ""
        val compactEta = extractCompactEta(text, title, "$subText $bigText")
        val extractedLoc = extractLocationHint(title, text, subText, bigText)

        return if (pkg == MAPS_PACKAGE) {
            val instruction = title.ifBlank { text }.ifBlank { "Navigating" }
            val meta = listOf(text, subText)
                .filter { it.isNotBlank() && it != instruction }
                .joinToString(" · ")
                .ifBlank { etaSource }
            ParsedLiveText(
                badgeLabel = badge,
                etaChip = compactEta.ifBlank { "NAV" },
                primaryInstruction = instruction,
                secondaryMeta = meta
            )
        } else {
            val instruction = title.ifBlank { bigText.lineSequence().firstOrNull() ?: appName }
            val baseMeta = text.ifBlank { bigText }.ifBlank { subText }
            val enrichedMeta = if (extractedLoc != null && !baseMeta.contains(extractedLoc, ignoreCase = true) && !instruction.contains(extractedLoc, ignoreCase = true)) {
                listOf(extractedLoc, baseMeta).filter { it.isNotBlank() }.joinToString(" · ")
            } else {
                baseMeta
            }
            ParsedLiveText(
                badgeLabel = badge,
                etaChip = compactEta.ifBlank { badge },
                primaryInstruction = instruction,
                secondaryMeta = enrichedMeta
            )
        }
    }

    fun extractLocationHint(vararg sources: String): String? {
        for (src in sources) {
            if (src.isBlank()) continue
            val m = LOCATION_REGEX.find(src)
            val loc = m?.groupValues?.getOrNull(1)?.trim()?.trimEnd('.', ',', ';')
            if (!loc.isNullOrBlank() && loc.length >= 3) return loc
        }
        return null
    }

    fun extractCompactEta(text: String, title: String, subText: String): String {
        val match = listOf(text, subText, title)
            .firstOrNull { ETA_REGEX.containsMatchIn(it) }
            ?.let { ETA_REGEX.find(it) }
        if (match != null) {
            return match.groupValues[1]
                .replace("mins", "m", ignoreCase = true)
                .replace("min", "m", ignoreCase = true)
                .replace("hrs", "h", ignoreCase = true)
                .replace("hr", "h", ignoreCase = true)
                .replace("kms", "km", ignoreCase = true)
                .replace("sec", "s", ignoreCase = true)
                .replace(" ", "")
        }
        val timeMatch = listOf(text, subText, title)
            .firstOrNull { TIME_ARRIVAL_REGEX.containsMatchIn(it) }
            ?.let { TIME_ARRIVAL_REGEX.find(it) }
        return timeMatch?.groupValues?.getOrNull(1)?.trim()?.replace(" ", "") ?: ""
    }
}
