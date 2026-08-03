package com.school.museum.data.qwen

data class QwenMessage(
    val role: String,
    val content: List<QwenContent>
)

data class QwenContent(
    val type: String,
    val text: String? = null,
    val image_url: QwenImageUrl? = null
)

data class QwenImageUrl(
    val url: String
)

data class QwenRequest(
    val model: String,
    val messages: List<QwenMessage>,
    val temperature: Double = 0.7
)

data class QwenResponse(
    val choices: List<QwenChoice>?
)

data class QwenChoice(
    val message: QwenChoiceMessage?
)

data class QwenChoiceMessage(
    val content: String?
)

data class QwenArtworkRecognition(
    val artworkName: String,
    val artist: String,
    val era: String,
    val style: String,
    val summary: String,
    val tags: List<String>
)

data class QwenConversationTurn(
    val role: String,
    val content: String
)

data class ArtworkConversationContext(
    val museumName: String,
    val artworkName: String,
    val artist: String,
    val era: String,
    val artworkStyle: String,
    val recognitionSummary: String,
    val verifiedKnowledge: String,
    val initialGuide: String,
    val guideStyle: String,
    val expertRole: String,
    val topic: String
)
