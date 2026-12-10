package com.sportspot.app.e2e

import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

// One class per screen size: Robolectric takes the device from @Config, which needs constants.

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w320dp-h640dp-xhdpi", fontScale = 1.3f)
class PlayerSmallPhoneE2eTest : PlayerJourneys(E2eDevice.SMALL_PHONE)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w411dp-h891dp-xxhdpi")
class PlayerPhoneE2eTest : PlayerJourneys(E2eDevice.PHONE)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "el-w393dp-h852dp-night-xxhdpi", fontScale = 1.15f)
class PlayerPhoneDarkGreekE2eTest : PlayerJourneys(E2eDevice.PHONE_DARK_GREEK)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w673dp-h841dp-xhdpi")
class PlayerFoldableE2eTest : PlayerJourneys(E2eDevice.FOLDABLE)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w1280dp-h800dp-land-mdpi")
class PlayerTabletE2eTest : PlayerJourneys(E2eDevice.TABLET)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w320dp-h640dp-xhdpi", fontScale = 1.3f)
class OwnerSmallPhoneE2eTest : OwnerJourneys(E2eDevice.SMALL_PHONE)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w411dp-h891dp-xxhdpi")
class OwnerPhoneE2eTest : OwnerJourneys(E2eDevice.PHONE)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "el-w393dp-h852dp-night-xxhdpi", fontScale = 1.15f)
class OwnerPhoneDarkGreekE2eTest : OwnerJourneys(E2eDevice.PHONE_DARK_GREEK)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w673dp-h841dp-xhdpi")
class OwnerFoldableE2eTest : OwnerJourneys(E2eDevice.FOLDABLE)

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [35], application = HiltTestApplication::class, qualifiers = "en-w1280dp-h800dp-land-mdpi")
class OwnerTabletE2eTest : OwnerJourneys(E2eDevice.TABLET)
