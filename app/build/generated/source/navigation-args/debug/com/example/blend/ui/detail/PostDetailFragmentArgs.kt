package com.example.blend.ui.detail

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class PostDetailFragmentArgs(
  public val postId: String,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("postId", this.postId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("postId", this.postId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): PostDetailFragmentArgs {
      bundle.setClassLoader(PostDetailFragmentArgs::class.java.classLoader)
      val __postId : String?
      if (bundle.containsKey("postId")) {
        __postId = bundle.getString("postId")
        if (__postId == null) {
          throw IllegalArgumentException("Argument \"postId\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"postId\" is missing and does not have an android:defaultValue")
      }
      return PostDetailFragmentArgs(__postId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): PostDetailFragmentArgs {
      val __postId : String?
      if (savedStateHandle.contains("postId")) {
        __postId = savedStateHandle["postId"]
        if (__postId == null) {
          throw IllegalArgumentException("Argument \"postId\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"postId\" is missing and does not have an android:defaultValue")
      }
      return PostDetailFragmentArgs(__postId)
    }
  }
}
