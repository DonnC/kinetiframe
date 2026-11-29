// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe

import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.donnclab.kinetiframe.backup.NoCloudBackup
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The open-source edition promises to work offline with no proprietary code. These checks fail the
 * build if it ever gains the network permission, a Google Play services class or cloud backup.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class FossEditionTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test fun `the open-source edition asks for no network permission`() {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        assertFalse(info.requestedPermissions.orEmpty().contains(android.Manifest.permission.INTERNET))
    }

    @Test fun `the open-source edition carries no Google Play services`() {
        val found = runCatching { Class.forName("com.google.android.gms.common.GoogleApiAvailability") }.isSuccess
        assertFalse(found)
    }

    @Test fun `the open-source edition has no cloud backup`() {
        assertSame(NoCloudBackup, AppContainer(context).cloudBackup)
    }
}
