package com.example.drawingapplication.vision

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
    val type: String = "OBJECT_LOCALIZATION",
    val maxResults: Int = 10
)

@Serializable
data class VisionApiResponse(
    val responses: List<VisionResponse>? = null
)

@Serializable
data class VisionResponse(
    val localizedObjectAnnotations: List<LocalizedObjectAnnotation>? = null
)

@Serializable
data class LocalizedObjectAnnotation(
    val mid: String,
    val name: String,
    val score: Float,
    val boundingPoly: BoundingPoly
)

@Serializable
data class BoundingPoly(
    val normalizedVertices: List<NormalizedVertex>
)

@Serializable
data class NormalizedVertex(
    val x: Float,
    val y: Float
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