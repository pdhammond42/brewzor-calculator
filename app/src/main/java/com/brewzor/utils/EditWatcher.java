/*
    This file is part of Brewzor.

    Copyright (C) 2026 Peter Hammond

    Brewzor is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Brewzor is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with Brewzor.  If not, see <http://www.gnu.org/licenses/>.

*/
package com.brewzor.utils;

import android.text.Editable;
import android.text.TextWatcher;

/**
 * Runs an action after the user edits a text entry, whichever keyboard they use.
 *
 * It starts disabled, so that filling in the entries while a screen is being set up does
 * not run the action. The action may itself change a watched entry.
 */
public final class EditWatcher implements TextWatcher {

	private final Runnable action;
	private boolean enabled;
	private boolean running;

	public EditWatcher(Runnable action) {
		this.action = action;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	@Override
	public void afterTextChanged(Editable s) {
		if (!enabled || running) return;
		running = true;
		try {
			action.run();
		} finally {
			running = false;
		}
	}

	@Override
	public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

	@Override
	public void onTextChanged(CharSequence s, int start, int before, int count) { }
}
