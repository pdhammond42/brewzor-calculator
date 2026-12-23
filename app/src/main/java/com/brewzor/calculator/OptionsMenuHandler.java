/*
    This file is part of Brewzor.

    Copyright (C) 2010 James Whiddon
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

import com.brewzor.calculator.R;

import android.app.Activity;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

public class OptionsMenuHandler {
	/* Handles item selections */
	static public boolean showMenu(Activity activity, MenuItem item) {
		int id = item.getItemId();
		Class<? extends Activity> screen;
		if (id == R.id.options_menu_settings) screen = BrewzorPreferencesActivity.class;
		else if (id == R.id.options_menu_about) screen = AboutActivity.class;
		else if (id == R.id.options_menu_help) screen = HelpActivity.class;
		else return false;
		activity.startActivity(new Intent(activity, screen));
		return true;
	}
	
	static public boolean createMenu(Activity activity, Menu menu) {
	    MenuInflater inflater = activity.getMenuInflater();
	    inflater.inflate(R.menu.options_menu, menu);
	    return true;
	}

}
