package com.lemuko.app.utils

import android.content.Context
import android.net.Uri
import org.osmdroid.bonuspack.kml.KmlDocument
import org.osmdroid.views.MapView
import java.io.BufferedInputStream
import java.util.zip.ZipInputStream

object KmlHelper {

    fun loadKmz(context: Context, map: MapView, uri: Uri) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val zipInputStream = ZipInputStream(BufferedInputStream(inputStream))
            
            var entry = zipInputStream.nextEntry
            while (entry != null) {
                // Look for the main KML file (often doc.kml, but can be any .kml)
                if (entry.name.endsWith(".kml", ignoreCase = true)) {
                    val kmlDocument = KmlDocument()
                    // Parse the KML stream
                    kmlDocument.parseKMLStream(zipInputStream, null)
                    
                    // Create overlay from the KML document
                    // The null styling parameter applies default styles
                    val kmlOverlay = kmlDocument.mKmlRoot.buildOverlay(map, null, null, kmlDocument)
                    
                    // Add the overlay to the map
                    map.overlays.add(kmlOverlay)
                    
                    // Force redraw
                    map.invalidate()
                    
                    // Zoom to bounds if possible
                    val bounds = kmlDocument.mKmlRoot.boundingBox
                    if (bounds != null) {
                       map.zoomToBoundingBox(bounds, true)
                    }
                    
                    break
                }
                entry = zipInputStream.nextEntry
            }
            // Close streams? KmlDocument might read fully. zipInputStream should be closed eventually.
            // In strict prod code, use 'use' block or try/finally.
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
