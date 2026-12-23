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

import android.app.ListActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Arrays;

import com.brewzor.calculator.preferences.Preferences;
import com.brewzor.calculator.R;

public class BrewzorActivity extends ListActivity {
	private ArrayAdapter<String> aa;
	private ArrayList<String> listCalculators;
	private String[] calculators;
		
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.main);
		
		Resources aResource = this.getResources();
		calculators = aResource.getStringArray(R.array.calculatorList);
		listCalculators = new ArrayList<String>(Arrays.asList(calculators));
		aa = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listCalculators);
		setListAdapter(aa);

		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getBaseContext());

		Preferences.init(prefs);
	}
	
	@Override
	protected void onListItemClick(ListView aL, View aV, int aPosition, long aId) {
		super.onListItemClick(aL, aV, aPosition, aId);
		launchCalculator(aPosition);
	}
		
	/* Creates the menu items */
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		return OptionsMenuHandler.createMenu(this, menu);
	}

	/* Handles item selections */
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		return OptionsMenuHandler.showMenu(this, item);
	}

	protected void launchCalculator(int calculatorId) {
		Intent i;
		switch (calculatorId) {
			case 0: i = new Intent(this, StrikeTemperatureCalculatorActivity.class); break;
			case 1: i = new Intent(this, GravityCorrectionCalculatorActivity.class); break;
			case 2: i = new Intent(this, MashInfusionCalculatorActivity.class); break;
			case 3: i = new Intent(this, DecoctionCalculatorActivity.class); break;
			case 4: i = new Intent(this, BatchSpargeCalculatorActivity.class); break;			
			case 5: i = new Intent(this, BoilOffCalculatorActivity.class); break;
			case 6: i = new Intent(this, CylinderVolumeCalculatorActivity.class); break;
			case 7: i = new Intent(this, CylinderHeightCalculatorActivity.class); break;
			case 8: i = new Intent(this, CarbonationCalculatorActivity.class); break;
			case 9: i = new Intent(this, HydrometerCorrectionCalculatorActivity.class); break;
			case 10: i = new Intent(this, AlcoholAttenuationCalculatorActivity.class); break;
			case 11: i = new Intent(this, RefractometerCalculatorActivity.class); break;
			case 12: i = new Intent(this, UnitConverterActivity.class); break;
			default: i = new Intent(this, BrewzorPreferencesActivity.class);
		}
		startActivity(i);
	}
}
