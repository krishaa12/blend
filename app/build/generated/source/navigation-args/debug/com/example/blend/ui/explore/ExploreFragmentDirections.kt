package com.example.blend.ui.explore

import android.os.Bundle
import androidx.navigation.NavDirections
import com.example.blend.R
import kotlin.Int
import kotlin.String

public class ExploreFragmentDirections private constructor() {
  private data class ActionExploreToOtherProfile(
    public val targetUserId: String,
  ) : NavDirections {
    public override val actionId: Int = R.id.actionExploreToOtherProfile

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("targetUserId", this.targetUserId)
        return result
      }
  }

  public companion object {
    public fun actionExploreToOtherProfile(targetUserId: String): NavDirections =
        ActionExploreToOtherProfile(targetUserId)
  }
}
