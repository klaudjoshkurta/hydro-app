package com.klaudjoshkurta.fishbowl.utils

import android.content.Context
import com.google.android.gms.common.moduleinstall.InstallStatusListener
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.android.gms.common.moduleinstall.ModuleInstallStatusUpdate.InstallState
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

internal sealed interface SubjectModelStatus {
    data object Ready : SubjectModelStatus
    data class Downloading(val progress: Float? = null) : SubjectModelStatus
    data object Unavailable : SubjectModelStatus
}

internal fun computeInstallProgress(bytesDownloaded: Long, totalBytes: Long): Float? =
    if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null

/**
 * Checks whether the Play Services Subject Segmentation optional module is available,
 * triggers an urgent download if missing, and emits download progress until ready or unavailable.
 */
internal fun ensureSubjectSegmenterReady(
    context: Context,
    segmenter: SubjectSegmenter,
): Flow<SubjectModelStatus> = callbackFlow {
    val client = ModuleInstall.getClient(context)
    var registeredListener: InstallStatusListener? = null

    val shouldAwait = try {
        if (client.areModulesAvailable(segmenter).await().areModulesAvailable()) {
            trySend(SubjectModelStatus.Ready)
            close()
            false
        } else {
            trySend(SubjectModelStatus.Downloading())
            val listener = InstallStatusListener { update ->
                when (update.installState) {
                    InstallState.STATE_PENDING,
                    InstallState.STATE_DOWNLOADING,
                    InstallState.STATE_DOWNLOAD_PAUSED,
                    -> {
                        val progress = update.progressInfo?.let {
                            computeInstallProgress(it.bytesDownloaded, it.totalBytesToDownload)
                        }
                        trySend(SubjectModelStatus.Downloading(progress))
                    }
                    InstallState.STATE_INSTALLING -> {
                        trySend(SubjectModelStatus.Downloading(1f))
                    }
                    InstallState.STATE_COMPLETED -> {
                        trySend(SubjectModelStatus.Ready)
                        close()
                    }
                    InstallState.STATE_FAILED,
                    InstallState.STATE_CANCELED,
                    -> {
                        trySend(SubjectModelStatus.Unavailable)
                        close()
                    }
                }
            }
            val request = ModuleInstallRequest.newBuilder()
                .addApi(segmenter)
                .setListener(listener)
                .build()
            registeredListener = listener
            val response = client.installModules(request).await()
            if (response.areModulesAlreadyInstalled()) {
                trySend(SubjectModelStatus.Ready)
                close()
                false
            } else {
                true
            }
        }
    } catch (e: CancellationException) {
        registeredListener?.let(client::unregisterListener)
        throw e
    } catch (_: Exception) {
        trySend(SubjectModelStatus.Unavailable)
        close()
        false
    }

    if (shouldAwait) {
        awaitClose {
            registeredListener?.let(client::unregisterListener)
        }
    } else {
        registeredListener?.let(client::unregisterListener)
    }
}
