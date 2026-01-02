package com.example.roue.data
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseOutQuart
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.roue.model.Gift
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel gérant la logique métier de la roue de la chance
 * Gère la rotation, la sélection aléatoire et l'état de la roue
 */
class WheelViewModel(
    private val coroutineScope: CoroutineScope,
    private val historyManager: HistoryManager,
    private val giftManager: GiftManager
) {
    val rotation = Animatable(0f)
    var rotationState by mutableStateOf(0f)
        private set

    var isSpinning by mutableStateOf(false)
        private set
    var winningGift by mutableStateOf<Gift?>(null)
        private set

    /**
     * Lance la roue avec un tirage aléatoire basé sur les probabilités
     *
     * @param gifts Liste des cadeaux disponibles
     * @param onSpinComplete Callback appelé lorsque la rotation est terminée
     */
    fun spinWheel(gifts: List<Gift>, onSpinComplete: (Gift) -> Unit) {
        if (isSpinning) return

        val selectedIndex = drawGiftByProbability(gifts)
        if (selectedIndex == -1) {
            // Tous les cadeaux sont épuisés
            return
        }

        isSpinning = true
        val selectedGift = gifts[selectedIndex]

        coroutineScope.launch {
            val anglePerSlice = 360f / gifts.size

            // 🎯 Les secteurs sont dessinés dans l'ordre de la liste gifts (forEachIndexed)
            // Le secteur i (index i) commence à: i * anglePerSlice - 90° (en haut)
            // Le centre du secteur i est à: (i + 0.5) * anglePerSlice - 90° dans le référentiel de la roue
            val centerAngleInWheelFrame = (selectedIndex + 0.5f) * anglePerSlice - 90f

            // 🔑 Le pointeur pointe vers -90° (en haut) dans le référentiel de l'écran
            // Dans Compose, rotate() tourne dans le sens ANTIHORAIRE (positif = antihoraire)
            // Si un point était à l'angle a dans le référentiel de la roue, après rotation r,
            // il est à l'angle (a + r) dans le référentiel de l'écran (car la roue tourne)
            // Pour que le centre soit sous le pointeur (-90°): centerAngleInWheelFrame + finalRotation = -90° (modulo 360)
            // Donc: finalRotation = -90° - centerAngleInWheelFrame (modulo 360)

            val targetRotationMod360 = (-90f - centerAngleInWheelFrame + 360f) % 360f

            // Rotation actuelle normalisée (modulo 360)
            val currentRotationValue = rotation.value
            val currentRotationMod360 = ((currentRotationValue % 360f) + 360f) % 360f

            // Nombre de tours supplémentaires pour l'effet visuel (beaucoup plus pour le réalisme)
            val spins = 50 * 360f

            // Delta nécessaire pour passer de la rotation actuelle à la rotation cible (modulo 360)
            var deltaRotation = targetRotationMod360 - currentRotationMod360
            if (deltaRotation < 0) deltaRotation += 360f
            // Rotation finale = rotation actuelle + tours + delta pour alignement précis
            val finalRotation = currentRotationValue + spins + deltaRotation
            // Animer la rotation avec une physique réaliste comme une vraie roue
            val animationJob: Job = launch {
                rotation.animateTo(
                    targetValue = finalRotation,
                    animationSpec = keyframes {
                        durationMillis = 4000 // 4 secondes pour un réalisme total
                        // Phase 1: Accélération franche (0-15%)
                        finalRotation * 0.15f at 600 using EaseInOutCubic

                        // Phase 2: Vitesse maximale constante (15-70%)
                        finalRotation * 0.70f at 2800 using EaseInOutCubic

                        // Phase 3: Ralentissement progressif naturel (70-100%)
                        finalRotation at 4000 using EaseOutQuart
                    }
                )
            }

            // Mettre à jour le state pendant l'animation pour déclencher les recompositions
            launch {
                while (animationJob.isActive) {
                    rotationState = rotation.value
                    delay(16) // ~60 FPS
                }
                rotationState = rotation.value // Dernière mise à jour
            }

            animationJob.join() // Attendre la fin de l'animation

            // Mettre à jour le stock et l'historique dans la base de données
            coroutineScope.launch {
                giftManager.updateGiftStock(selectedGift.id, selectedGift.stock - 1)
                historyManager.addEntry(
                    giftName = selectedGift.name,
                    stockRemaining = selectedGift.stock - 1,
                    imageResId = selectedGift.imageResId
                )
            }

            winningGift = selectedGift
            isSpinning = false
            onSpinComplete(selectedGift)
        }
    }

    /**
     * Réinitialise le résultat gagnant (pour fermer le dialog)
     */
    fun clearWinningGift() {
        winningGift = null
    }

    /**
     * Sélectionne un cadeau aléatoirement selon les probabilités
     * Les cadeaux épuisés (stock = 0) sont exclus du tirage
     *
     * @param gifts Liste des cadeaux
     * @return Index du cadeau sélectionné, ou -1 si tous sont épuisés
     */
    private fun drawGiftByProbability(gifts: List<Gift>): Int {
        val available = gifts.filter { it.isAvailable() }
        if (available.isEmpty()) return -1

        val total = available.sumOf { it.probability.toDouble() }
        if (total <= 0) return -1

        var rand = kotlin.random.Random.nextDouble() * total
        for (gift in available) {
            rand -= gift.probability
            if (rand <= 0) return gifts.indexOf(gift)
        }

        return gifts.indexOf(available.last())
    }
}

