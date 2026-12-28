package com.northfield.cornerbell.domain.engine

import com.northfield.cornerbell.domain.model.ComboDeck
import com.northfield.cornerbell.domain.model.StrikeCategory
import com.northfield.cornerbell.domain.model.StrikeToken
import kotlin.random.Random

data class GeneratedCombo(
    val tokens: List<StrikeToken>,
    val teleprompterText: String,
    val spokenPhrase: String,
    val hasDefenseTag: Boolean,
)

object MarkovComboGenerator {
    private val offenseTransitions: Map<String, Map<String, Double>> = mapOf(
        "jab" to mapOf("cross" to 3.4, "lead_hook" to 2.2, "jab" to 1.8, "low_kick" to 2.0, "teep" to 1.5, "slip" to 1.6),
        "cross" to mapOf(
            "lead_hook" to 3.2,
            "low_kick" to 2.5,
            "lead_upper" to 1.9,
            "roll" to 2.0,
            "pivot" to 1.5,
            "knee" to 1.4,
        ),
        "lead_hook" to mapOf("cross" to 3.0, "rear_upper" to 2.0, "low_kick" to 2.4, "roll" to 2.1, "body_hook" to 1.5),
        "rear_hook" to mapOf("lead_hook" to 2.6, "switch_kick" to 2.0, "slip" to 1.8, "elbow" to 1.5),
        "lead_upper" to mapOf("cross" to 2.8, "rear_hook" to 2.2, "lead_hook" to 1.8, "pivot" to 1.4),
        "rear_upper" to mapOf("lead_hook" to 3.0, "cross" to 2.0, "low_kick" to 1.8, "roll" to 1.5),
        "body_hook" to mapOf("lead_hook" to 2.5, "cross" to 2.4, "rear_upper" to 1.9, "pivot" to 1.8),
        "teep" to mapOf("cross" to 2.6, "jab" to 2.2, "switch_kick" to 2.0, "check" to 1.4),
        "low_kick" to mapOf("jab" to 2.4, "cross" to 2.2, "check" to 1.8, "pivot" to 1.6),
        "switch_kick" to mapOf("cross" to 2.8, "lead_hook" to 2.0, "elbow" to 1.7, "check" to 1.5),
        "knee" to mapOf("elbow" to 2.6, "lead_hook" to 2.0, "sprawl" to 1.5, "pivot" to 1.4),
        "elbow" to mapOf("knee" to 2.4, "lead_hook" to 1.8, "pivot" to 1.8, "roll" to 1.4),
        "slip" to mapOf("cross" to 3.0, "lead_hook" to 2.4, "lead_upper" to 2.2, "body_hook" to 1.8),
        "roll" to mapOf("lead_hook" to 3.0, "cross" to 2.6, "pivot" to 1.8),
        "check" to mapOf("cross" to 2.6, "teep" to 2.2, "low_kick" to 2.0),
        "sprawl" to mapOf("jab" to 2.8, "cross" to 2.4, "knee" to 2.0),
        "pivot" to mapOf("jab" to 2.5, "cross" to 2.2, "low_kick" to 1.8),
    )

    fun generate(
        deck: ComboDeck,
        catalog: Map<String, StrikeToken> = DefaultCombatCatalog.strikeTokensById,
        random: Random = Random.Default,
    ): GeneratedCombo {
        val activePool = deck.strikeWeights.entries
            .filter { it.value > 0 && catalog.containsKey(it.key) }
            .mapNotNull { (id, weight) -> catalog[id]?.let { it to weight.toDouble() } }

        val fallbackPool = if (activePool.isEmpty()) {
            listOfNotNull(
                catalog["jab"]?.to(5.0),
                catalog["cross"]?.to(4.0),
                catalog["lead_hook"]?.to(3.0),
            )
        } else {
            activePool
        }

        val minLen = deck.minComboLength.coerceIn(1, 5)
        val maxLen = deck.maxComboLength.coerceIn(minLen, 6)
        val targetLength = if (minLen == maxLen) minLen else random.nextInt(minLen, maxLen + 1)

        val offensePool = fallbackPool.filter { it.first.category != StrikeCategory.DEFENSE }
        val defensePool = fallbackPool.filter {
            it.first.category == StrikeCategory.DEFENSE || it.first.category == StrikeCategory.GRAPPLING
        }

        val chosen = mutableListOf<StrikeToken>()
        val startPool = offensePool.ifEmpty { fallbackPool }
        var current = weightedPick(startPool, random)
        chosen.add(current)

        while (chosen.size < targetLength) {
            val shouldInjectDefense = defensePool.isNotEmpty() &&
                current.category != StrikeCategory.DEFENSE &&
                random.nextFloat() < deck.defenseProbability.coerceIn(0f, 0.85f)

            val candidatePool = if (shouldInjectDefense) defensePool else offensePool.ifEmpty { fallbackPool }
            val transitionMap = offenseTransitions[current.id].orEmpty()
            val scored = candidatePool.map { (token, deckWeight) ->
                val transBoost = transitionMap[token.id] ?: 1.0
                val repeatPenalty = if (token.id == current.id && token.id != "jab") 0.25 else 1.0
                token to (deckWeight * transBoost * repeatPenalty).coerceAtLeast(0.05)
            }
            current = weightedPick(scored, random)
            chosen.add(current)
        }

        val hasDefense = chosen.any {
            it.category == StrikeCategory.DEFENSE || it.category == StrikeCategory.GRAPPLING
        }
        return GeneratedCombo(
            tokens = chosen,
            teleprompterText = chosen.joinToString("  •  ") { it.teleprompterLabel },
            spokenPhrase = chosen.joinToString(", ") { it.spokenLabel },
            hasDefenseTag = hasDefense,
        )
    }

    private fun weightedPick(
        items: List<Pair<StrikeToken, Double>>,
        random: Random,
    ): StrikeToken {
        val total = items.sumOf { it.second.coerceAtLeast(0.0) }
        if (total <= 0.0) return items.first().first
        var r = random.nextDouble(total)
        for ((token, weight) in items) {
            r -= weight.coerceAtLeast(0.0)
            if (r <= 0.0) return token
        }
        return items.last().first
    }
}
