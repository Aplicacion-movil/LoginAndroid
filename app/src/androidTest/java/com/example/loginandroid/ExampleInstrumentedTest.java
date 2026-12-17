package com.example.loginandroid;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loginandroid.ui.fragments.CarritoFragment;
import com.example.loginandroid.ui.fragments.CatalogoFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.junit.Test;
import org.junit.runner.RunWith;

/** Prueba instrumentada que se ejecuta en un dispositivo Android. */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.loginandroid", appContext.getPackageName());
    }

    @Test
    public void navigationKeepsTheBasketSelectedWhenActivityIsRecreated() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                BottomNavigationView navigation = activity.findViewById(R.id.bottomNavigation);
                assertEquals(R.id.nav_catalog, navigation.getSelectedItemId());
                assertTrue(activity.getSupportFragmentManager().findFragmentById(R.id.mainContentContainer)
                        instanceof CatalogoFragment);

                navigation.setSelectedItemId(R.id.nav_basket);
                Fragment basket = activity.getSupportFragmentManager().findFragmentById(R.id.mainContentContainer);
                assertTrue(basket instanceof CarritoFragment);
                navigation.setSelectedItemId(R.id.nav_basket);
                assertSame(basket, activity.getSupportFragmentManager().findFragmentById(R.id.mainContentContainer));
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                BottomNavigationView navigation = activity.findViewById(R.id.bottomNavigation);
                assertEquals(R.id.nav_basket, navigation.getSelectedItemId());
                assertTrue(activity.getSupportFragmentManager().findFragmentById(R.id.mainContentContainer)
                        instanceof CarritoFragment);
            });
        }
    }
}
