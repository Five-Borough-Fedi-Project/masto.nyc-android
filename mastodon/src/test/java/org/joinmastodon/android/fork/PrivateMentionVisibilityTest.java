package org.joinmastodon.android.fork;

import android.os.Bundle;

import org.joinmastodon.android.fragments.ComposeFragment;
import org.joinmastodon.android.model.Preferences;
import org.joinmastodon.android.model.StatusPrivacy;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/** A message started from the profile's private mention button must never open as a public post. */
@Config(sdk=35)
@RunWith(RobolectricTestRunner.class)
public class PrivateMentionVisibilityTest{
	@Test
	public void private_mention_stays_private_when_posts_default_to_public() throws Exception{
		Bundle args=new Bundle();
		args.putString("account", "no such session");
		args.putSerializable("visibility", StatusPrivacy.DIRECT);
		ComposeFragment fragment=new ComposeFragment();
		fragment.setArguments(args);

		Method load=ComposeFragment.class.getDeclaredMethod("loadDefaultStatusVisibility", Bundle.class);
		load.setAccessible(true);
		// The arguments are read first, then it looks up the account's preferences, and there's no account here
		InvocationTargetException x=assertThrows(InvocationTargetException.class, ()->load.invoke(fragment, (Bundle) null));
		assertTrue(x.getCause() instanceof IllegalStateException);

		Preferences prefs=new Preferences();
		prefs.postingDefaultVisibility=StatusPrivacy.PUBLIC;
		Method apply=ComposeFragment.class.getDeclaredMethod("applyPreferencesForPostVisibility", Preferences.class, Bundle.class);
		apply.setAccessible(true);
		apply.invoke(fragment, prefs, null);

		Field visibility=ComposeFragment.class.getDeclaredField("statusVisibility");
		visibility.setAccessible(true);
		assertEquals(StatusPrivacy.DIRECT, visibility.get(fragment));
	}
}
