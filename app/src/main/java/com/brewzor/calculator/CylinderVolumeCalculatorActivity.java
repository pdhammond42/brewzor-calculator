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

import com.brewzor.calculator.preferences.Preferences;
import com.brewzor.calculator.R;
import com.brewzor.converters.Volume;
import com.brewzor.converters.Distance;
import com.brewzor.utils.NumberFormat;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class CylinderVolumeCalculatorActivity extends CalculatorActivity {
	
	private EditText diameterEntry;
	private TextView diameterUnitType;
	private EditText heightEntry;
	private TextView heightUnitType;
	private EditText falseBottomHeightEntry;
	private TextView falseBottomHeightUnitType;
	private TextView calculatedVolume;
	private TextView calculatedVolumeUnitType;

	private TextView correctForExpansion;
	private boolean correctForExpansionPref;
	private double expansionValue;
	
	private SharedPreferences prefs;

	private Distance.Unit distanceType;
	private Volume.Unit volumeType;
	
	private Distance diameter;
	private Distance height;
	private Distance falseBottomHeight;
	private Volume volume;
	private Button heatCorrectionButton;
	
	private enum Expansion {
		NONE, 
		HEAT,
		COOL
	}

	private Expansion expansion;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(getString(R.string.window_title_format, getString(R.string.app_name), getString(R.string.cylinder_volume)));
        setContentView(R.layout.calculator_cylinder_volume);

        prefs = PreferenceManager.getDefaultSharedPreferences(getBaseContext());

        heatCorrectionButton = (Button) findViewById(R.id.correctForExpansion);        
        heatCorrectionButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {
				toggleButton();
			}
        });

        calculatedVolume = (TextView) findViewById(R.id.calculatedVolume); 
        calculatedVolumeUnitType = (TextView) findViewById(R.id.calculatedVolumeUnitType);
        
        diameterEntry = (EditText) findViewById(R.id.diameterEntry);
        recalculateOnEdit(diameterEntry);
        diameterUnitType = (TextView) findViewById(R.id.diameterUnitType);

        heightEntry = (EditText) findViewById(R.id.heightEntry);
        recalculateOnEdit(heightEntry);
        heightUnitType = (TextView) findViewById(R.id.heightUnitType);
        
        falseBottomHeightEntry = (EditText) findViewById(R.id.falseBottomHeightEntry);
        recalculateOnEdit(falseBottomHeightEntry);
        falseBottomHeightUnitType = (TextView) findViewById(R.id.falseBottomHeightUnitType);

        correctForExpansion = (TextView) findViewById(R.id.correctForExpansion);
        
    	diameter = new Distance(0.0, Distance.Unit.INCH, getBaseContext(), prefs);
    	height = new Distance(0.0, Distance.Unit.INCH, getBaseContext(), prefs);
    	falseBottomHeight = new Distance(0.0, Distance.Unit.INCH, getBaseContext(), prefs);
    	volume = new Volume(0.0, Volume.Unit.GALLON, getBaseContext(), prefs);
	
    	expansion = Expansion.NONE;
    	
	}

	private void toggleButton() {
		switch (expansion) {
			case HEAT:
				expansion = Expansion.COOL;
				break;
			case COOL:
				expansion = Expansion.NONE;
				break;
			case NONE:
			default:
				expansion = Expansion.HEAT;					
		}
		setButtonText();
		calculate();
	}		

	private void setButtonText() {
		switch (expansion) {
			case HEAT:
				heatCorrectionButton.setText(getString(R.string.correct_for_expansion_format, expansionValue));
				break;
			case COOL:
				heatCorrectionButton.setText(getString(R.string.correct_for_loss_format, expansionValue));
				break;
			case NONE:
			default:
				heatCorrectionButton.setText(getString(R.string.no_expansion));
		}
	}

	@Override
	protected void calculate() {
		
		diameter.setValue(diameterEntry, 0.0);
		height.setValue(heightEntry, 0.0);
		falseBottomHeight.setValue(falseBottomHeightEntry, 0.0);

		volume.setValue(java.lang.Math.PI * java.lang.Math.pow((diameter.getValue() / 2), 2) * (height.getValue() + falseBottomHeight.getValue()));

		switch (distanceType) {
			case INCH:
				volume.setType(Volume.Unit.CUBIC_INCH);
				break;
			case CENTIMETER:
				volume.setType(Volume.Unit.MILLILITER);
				break;		
		}

		if (correctForExpansionPref) {
			
			correctForExpansion.setVisibility(View.VISIBLE);
			switch (expansion) {
				case HEAT:
					volume.setValue(volume.getValue() * (1.0 + (expansionValue / 100.0)));
					break;
				case COOL:
					volume.setValue(volume.getValue() * (1.0 - (expansionValue / 100.0)));
					break;
				case NONE:
				default:
			}

		} else {
			correctForExpansion.setText("");
			correctForExpansion.setVisibility(View.GONE);
		}

		volume.convert(volumeType);
		calculatedVolume.setText(volume.toString());
		
	}
	
	@Override
	protected void getPrefs() {

		expansionValue = NumberFormat.parseDouble(prefs.getString(Preferences.KETTLE_COOLING_LOSS, "4.00"), 4.0);
        correctForExpansionPref = prefs.getBoolean(Preferences.KETTLE_CORRECT_FOR_EXPANSION, false);

        if (correctForExpansionPref) {
        	heatCorrectionButton.setVisibility(View.VISIBLE);
        } else {
        	heatCorrectionButton.setVisibility(View.GONE);
        }

		volumeType = volume.typeFromPref(Preferences.BATCH_VOLUME_UNIT, Volume.Unit.GALLON);
        volume.setType(volumeType);
    	calculatedVolumeUnitType.setText(volume.getLabelPlural());
		
		distanceType = diameter.typeFromPref(Preferences.KETTLE_DISTANCE_UNIT, Distance.Unit.INCH);
		height.setType(distanceType);
        heightUnitType.setText(height.getLabelAbbr());
		
		diameterEntry.setText(prefs.getString(Preferences.KETTLE_DIAMETER, "0.00"));
        diameter.setType(distanceType);
        diameterUnitType.setText(diameter.getLabelAbbr());
        
        falseBottomHeightEntry.setText(prefs.getString(Preferences.KETTLE_FALSE_BOTTOM_HEIGHT, "0.00"));		
        falseBottomHeight.setType(distanceType);
        falseBottomHeightUnitType.setText(falseBottomHeight.getLabelAbbr());
     
        setButtonText();
        
	}
	
}
