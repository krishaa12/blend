package com.example.blend.ui.feed

import android.os.Bundle
import androidx.navigation.NavDirections
import com.example.blend.R
import kotlin.Int
import kotlin.String

public class FeedFragmentDirections private constructor() {
  private data class ActionFeedToPostDetail(
    public val postId: String,
  ) : NavDirections {
    public override val actionId: Int = R.id.actionFeedToPostDetail

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("postId", this.postId)
        return result
      }
  }

  public companion object {
    public fun actionFeedToPostDetail(postId: String): NavDirections =
        ActionFeedToPostDetail(postId)
  }
}
