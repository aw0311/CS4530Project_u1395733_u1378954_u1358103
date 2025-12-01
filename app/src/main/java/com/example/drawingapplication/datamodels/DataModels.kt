package com.example.drawingapplication.datamodels

import kotlinx.serialization.Serializable

@Serializable
data class VisionApiRequest(
    val requests: List<VisionRequest>
)

@Serializable
data class VisionRequest(
    val image: VisionImage,
    val features: List<Feature>
)

@Serializable
data class VisionImage(
    val content: String
)

@Serializable
data class Feature(
    val type: String, //= "OBJECT_LOCALIZATION",
    val maxResults: Int = 20
)

@Serializable
data class VisionApiResponse(
    val responses: List<VisionResponse>? = null
)

@Serializable
data class VisionResponse(
    val localizedObjectAnnotations: List<LocalizedObjectAnnotation>? = null,
    val labelAnnotations: List<LabelAnnotation>? = null
)

@Serializable
data class LabelAnnotation(
    val mid: String? = null,
    val description: String? = null,
    val score: Float? = 0f,
    val topicality: Float? = 0f
)

@Serializable
data class LocalizedObjectAnnotation(
    val mid: String? = null,
    val name: String? = null,
    val score: Float? = 0f,
    val boundingPoly: BoundingPoly
)

@Serializable
data class BoundingPoly(
    val normalizedVertices: List<NormalizedVertex>
)

@Serializable
data class NormalizedVertex(
    val x: Float = 0f,
    val y: Float = 0f
)

data class DetectedObject(
    val name: String,
    val confidence: Float,
    val boundingBox: BoundingBox
)

data class BoundingBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

@Serializable
data class CloudDrawing(
    val id: String = "",
    val name: String = "",
    val timestamp: Long = 0L,
    val userId: String = "",
    val userEmail: String = "",
    val imageUrl: String = "",
    val localDrawingId: Long = 0L
)

@Serializable
data class DrawingUploadState(
    val isUploading: Boolean = false,
    val progress: Float = 0f,
    val error: String? = null,
    val isSuccess: Boolean = false
)