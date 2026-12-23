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
package com.brewzor;

import static org.junit.Assert.assertEquals;

import android.content.SharedPreferences;

import com.brewzor.calculator.preferences.Preferences;
import com.brewzor.converters.Gravity;
import com.brewzor.converters.Mass;
import com.brewzor.converters.Pressure;
import com.brewzor.converters.Temperature;
import com.brewzor.converters.Volume;
import com.brewzor.utils.NumberFormat;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public class UnitsTest {

	private final Map<String, Object> stored = new HashMap<>();
	private final SharedPreferences prefs = fakePreferences(stored);

	@Test
	public void gravityKeepsItsThirdDecimal() {
		Gravity g = new Gravity(1.048, Gravity.Unit.SG, null, prefs);
		assertEquals("1.048", g.toString());
		assertEquals(48.0, g.compare(Gravity.Unit.GU), 1e-9);
	}

	@Test
	public void gravityConvertsToPlatoAndBack() {
		Gravity g = new Gravity(1.048, Gravity.Unit.SG, null, prefs);
		g.convert(Gravity.Unit.PLATO);
		assertEquals(11.9, g.getValue(), 0.05);
		g.convert(Gravity.Unit.SG);
		assertEquals(1.048, g.getValue(), 0.0005);
	}

	@Test
	public void brixUsesTheCorrectionFactor() {
		stored.put(Preferences.GLOBAL_REFRACTOMETER_CORRECTION_FACTOR, "1,04");
		Gravity g = new Gravity(10.4, Gravity.Unit.BRIX, null, prefs);
		assertEquals(10.0, g.compare(Gravity.Unit.PLATO), 1e-9);
	}

	@Test
	public void temperature() {
		assertEquals(100.0, new Temperature(212, Temperature.Unit.FAHRENHEIT, null, prefs).compare(Temperature.Unit.CELSIUS), 1e-9);
		assertEquals(152.6, new Temperature(67, Temperature.Unit.CELSIUS, null, prefs).compare(Temperature.Unit.FAHRENHEIT), 1e-9);
	}

	@Test
	public void volumeMassAndPressure() {
		assertEquals(3.785, new Volume(1, Volume.Unit.GALLON, null, prefs).compare(Volume.Unit.LITER), 0.001);
		assertEquals(4.0, new Volume(1, Volume.Unit.GALLON, null, prefs).compare(Volume.Unit.QUART), 0.001);
		assertEquals(231.0, new Volume(1, Volume.Unit.GALLON, null, prefs).compare(Volume.Unit.CUBIC_INCH), 0.01);
		assertEquals(2.2046, new Mass(1, Mass.Unit.KILOGRAM, null, prefs).compare(Mass.Unit.POUND), 0.001);
		assertEquals(453.59, new Mass(1, Mass.Unit.POUND, null, prefs).compare(Mass.Unit.GRAM), 0.01);
		assertEquals(101.325, new Pressure(1, Pressure.Unit.ATMOSPHERE, null, prefs).compare(Pressure.Unit.KPA), 0.01);
	}

	@Test
	public void everyVolumeUnitConvertsThereAndBack() {
		for (Volume.Unit from : Volume.Unit.values()) {
			for (Volume.Unit to : Volume.Unit.values()) {
				Volume v = new Volume(10, from, null, prefs);
				v.convert(to);
				v.convert(from);
				assertEquals(from + " to " + to, 10, v.getValue(), 0.01);
			}
		}
	}

	@Test
	public void roundsOnlyForDisplay() {
		Volume v = new Volume(4.359, Volume.Unit.LITER, null, prefs);
		assertEquals(4.359, v.getValue(), 0);
		assertEquals("4.36", v.toString());
		v.setValue(Double.POSITIVE_INFINITY);
		assertEquals("0.00", v.toString());
		assertEquals("1.050", new Gravity(1.05, Gravity.Unit.SG, null, prefs).toString());
	}

	@Test
	public void acceptsADecimalComma() {
		assertEquals(1.048, NumberFormat.parseDouble("1,048", 0), 0);
		assertEquals(1.048, NumberFormat.parseDouble("1.048", 0), 0);
		assertEquals(7, NumberFormat.parseDouble("", 7), 0);
	}

	@Test
	public void storesDefaultsOnceAndKeepsChanges() {
		Preferences.init(prefs);
		assertEquals("US", stored.get(Preferences.GLOBAL_UNIT_CHANGE));
		assertEquals("1.04", stored.get(Preferences.GLOBAL_REFRACTOMETER_CORRECTION_FACTOR));
		assertEquals("GALLON", stored.get(Preferences.BATCH_MASH_VOLUME_UNIT));

		stored.put(Preferences.GLOBAL_BEER_COLOR_UNIT, "EBC");
		Preferences.init(prefs);
		assertEquals("EBC", stored.get(Preferences.GLOBAL_BEER_COLOR_UNIT));
	}

	private static SharedPreferences fakePreferences(Map<String, Object> stored) {
		ClassLoader loader = UnitsTest.class.getClassLoader();
		Object editor = Proxy.newProxyInstance(loader, new Class<?>[] {SharedPreferences.Editor.class}, (self, method, args) -> {
			if (method.getName().startsWith("put")) {
				stored.put((String) args[0], args[1]);
				return self;
			}
			if (method.getName().equals("commit")) return true;
			throw new UnsupportedOperationException(method.getName());
		});
		return (SharedPreferences) Proxy.newProxyInstance(loader, new Class<?>[] {SharedPreferences.class}, (self, method, args) -> {
			if (method.getName().equals("edit")) return editor;
			if (method.getName().startsWith("get")) return stored.getOrDefault((String) args[0], args[1]);
			throw new UnsupportedOperationException(method.getName());
		});
	}
}
