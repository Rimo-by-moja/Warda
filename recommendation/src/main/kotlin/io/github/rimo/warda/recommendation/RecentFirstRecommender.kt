package io.github.rimo.warda.recommendation

import io.github.rimo.warda.core.Recommender
import io.github.rimo.warda.core.SavedVideo

/**
 * Placeholder until Milestone 4: most recently opened first. It builds no interest profile.
 */
class RecentFirstRecommender : Recommender {
    override fun rank(candidates: List<SavedVideo>): List<SavedVideo> =
        candidates.sortedByDescending { it.lastOpenedAtMillis }
}
