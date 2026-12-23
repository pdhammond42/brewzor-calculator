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
package com.brewzor.calculator;

import android.app.Activity;
import android.os.Build;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ScrollView;

import com.brewzor.utils.EditWatcher;

/**
 * Base for the calculator screens. The result is recalculated whenever the screen is
 * shown and whenever one of the watched entries is edited.
 */
abstract class CalculatorActivity extends Activity {

	private final EditWatcher watcher = new EditWatcher(this::calculate);

	/** Reads the units and defaults from the preferences. Always called before calculate(). */
	protected abstract void getPrefs();

	/** Reads the entries and shows the result. */
	protected abstract void calculate();

	/** Shows the layout clear of the system bars, scrolling if the keyboard leaves too little room. */
	@Override
	public void setContentView(int layout) {
		ScrollView scroll = new ScrollView(this);
		scroll.setFitsSystemWindows(true);
		scroll.setFillViewport(true);
		// Take the focus at first. An entry that already has it does not select its text when tapped.
		scroll.setFocusableInTouchMode(true);
		scroll.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) scroll.setDefaultFocusHighlightEnabled(false);
		getLayoutInflater().inflate(layout, scroll);
		setContentView(scroll);
	}

	protected final void recalculateOnEdit(EditText entry) {
		entry.addTextChangedListener(watcher);
	}

	@Override
	protected void onResume() {
		super.onResume();
		getPrefs();
		calculate();
		watcher.setEnabled(true);
	}

	@Override
	protected void onPause() {
		watcher.setEnabled(false);
		super.onPause();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		return OptionsMenuHandler.createMenu(this, menu);
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		return OptionsMenuHandler.showMenu(this, item);
	}
}
