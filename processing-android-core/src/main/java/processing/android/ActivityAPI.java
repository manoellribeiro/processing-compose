/* -*- mode: java; c-basic-offset: 2; indent-tabs-mode: nil -*- */

/*
  Part of the Processing project - http://processing.org

  Copyright (c) 2016-21 The Processing Foundation

  Modified by Processing Compose, 2026-12-07: removed Fragment hosting (PFragment).
  Modified by Processing Compose, 2026-12-07: removed back button, menu and Activity hooks.
  See processing-android-core/CORE_CHANGES.md.

  This library is free software; you can redistribute it and/or
  modify it under the terms of the GNU Lesser General Public
  License version 2.1 as published by the Free Software Foundation.

  This library is distributed in the hope that it will be useful,
  but WITHOUT ANY WARRANTY; without even the implied warranty of
  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
  Lesser General Public License for more details.

  You should have received a copy of the GNU Lesser General
  Public License along with this library; if not, write to the
  Free Software Foundation, Inc., 59 Temple Place, Suite 330,
  Boston, MA  02111-1307  USA
*/

package processing.android;

import android.view.Window;


// Methods that should be implemented in PApplet to maintain backward
// compatibility with (some) functionality available from Activity/Fragment
public interface ActivityAPI {
  // Lifecycle events
  public void onDestroy();
  public void onPause();
  public void onResume();

  // Activity management
  public Window getWindow();
}
