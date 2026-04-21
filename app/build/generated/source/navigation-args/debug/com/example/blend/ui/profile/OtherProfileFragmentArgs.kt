package com.example.blend.ui.profile

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class OtherProfileFragmentArgs(
  public val targetUserId: String,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("targetUserId", this.targetUserId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("targetUserId", this.targetUserId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): OtherProfileFragmentArgs {
      bundle.setClassLoader(OtherProfileFragmentArgs::class.java.classLoader)
      val __targetUserId : String?
      if (bundle.containsKey("targetUserId")) {
        __targetUserId = bundle.getString("targetUserId")
        if (__targetUserId == null) {
          throw IllegalArgumentException("Argument \"targetUserId\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"targetUserId\" is missing and does not have an android:defaultValue")
      }
      return OtherProfileFragmentArgs(__targetUserId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): OtherProfileFragmentArgs {
      val __targetUserId : String?
      if (savedStateHandle.contains("targetUserId")) {
        __targetUserId = savedStateHandle["targetUserId"]
        if (__targetUserId == null) {
          throw IllegalArgumentException("Argument \"targetUserId\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"targetUserId\" is missing and does not have an android:defaultValue")
      }
      return OtherProfileFragmentArgs(__targetUserId)
    }
  }
}
