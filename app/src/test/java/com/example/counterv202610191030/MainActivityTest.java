package com.example.counterv202610191030;

import android.content.res.Resources;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 37)
public class MainActivityTest {

    @Test
    public void launch_showsPlaceholdersAndEmptyHistory() {
        MainActivity activity = launch().get();

        assertEquals(activity.getString(R.string.result_placeholder), text(activity, R.id.tvSentences));
        assertEquals(activity.getString(R.string.result_placeholder), text(activity, R.id.tvWords));
        assertEquals(activity.getString(R.string.result_placeholder), text(activity, R.id.tvCharacters));
        assertEquals(activity.getString(R.string.result_placeholder), text(activity, R.id.tvNumbers));
        assertEquals(View.VISIBLE, activity.findViewById(R.id.tvHistoryEmpty).getVisibility());
        assertEquals(0, history(activity).getChildCount());
        assertEquals("", input(activity).getText().toString());
    }

    @Test
    public void calculate_rejectsEmptyAndWhitespaceWithoutHistory() {
        MainActivity activity = launch().get();

        click(activity, R.id.btnCalculate);
        assertEquals(activity.getString(R.string.error_empty_input), error(activity));
        assertEquals(0, history(activity).getChildCount());
        assertEquals(View.VISIBLE, activity.findViewById(R.id.tvHistoryEmpty).getVisibility());

        input(activity).setText(" \n\t ");
        click(activity, R.id.btnCalculate);
        assertEquals(activity.getString(R.string.error_empty_input), error(activity));
        assertEquals(0, history(activity).getChildCount());
        assertEquals(activity.getString(R.string.result_placeholder), text(activity, R.id.tvSentences));
    }

    @Test
    public void typing_clearsErrorOnlyWhenTextIsNotBlank() throws Exception {
        MainActivity activity = launch().get();
        click(activity, R.id.btnCalculate);
        assertNotNull(layout(activity).getError());

        TextWatcher watcher = textWatcher(input(activity));
        watcher.beforeTextChanged(null, 0, 0, 0);
        watcher.onTextChanged(null, 0, 0, 0);
        watcher.afterTextChanged(null);
        assertEquals(activity.getString(R.string.error_empty_input), error(activity));

        watcher.onTextChanged("   ", 0, 0, 3);
        assertEquals(activity.getString(R.string.error_empty_input), error(activity));

        input(activity).setText("Labas");
        assertNull(layout(activity).getError());
    }

    @Test
    public void calculate_showsMetricsAppendsHistoryAndScrolls() {
        MainActivity activity = launch().get();
        input(activity).setText("Labas rytas");

        click(activity, R.id.btnCalculate);

        assertNull(layout(activity).getError());
        assertEquals("1", text(activity, R.id.tvSentences));
        assertEquals("2", text(activity, R.id.tvWords));
        assertEquals("11", text(activity, R.id.tvCharacters));
        assertEquals("0", text(activity, R.id.tvNumbers));
        assertEquals(View.GONE, activity.findViewById(R.id.tvHistoryEmpty).getVisibility());
        assertEquals(1, history(activity).getChildCount());
        assertEquals(
                activity.getString(R.string.history_line, "Labas rytas", 1, 2, 11, 0),
                ((TextView) history(activity).getChildAt(0)).getText().toString()
        );
    }

    @Test
    public void calculate_secondEntryUpdatesMetricsAndKeepsBothRows() {
        MainActivity activity = launch().get();
        input(activity).setText("Labas rytas");
        click(activity, R.id.btnCalculate);

        input(activity).setText("Šiandien graži diena");
        click(activity, R.id.btnCalculate);

        TextAnalyzer.Result result = new TextAnalyzer().analyze("Šiandien graži diena");
        assertEquals(String.valueOf(result.sentences), text(activity, R.id.tvSentences));
        assertEquals(String.valueOf(result.words), text(activity, R.id.tvWords));
        assertEquals(String.valueOf(result.characters), text(activity, R.id.tvCharacters));
        assertEquals(String.valueOf(result.numbers), text(activity, R.id.tvNumbers));
        assertEquals(2, history(activity).getChildCount());
        assertTrue(((TextView) history(activity).getChildAt(0)).getText().toString().contains("Labas rytas"));
        assertTrue(((TextView) history(activity).getChildAt(1)).getText().toString().contains("Šiandien graži diena"));
    }

    @Test
    public void calculate_multilineInputKeepsCharacterCountInHistory() {
        MainActivity activity = launch().get();
        String source = "Labas\r\nrytas";
        input(activity).setText(source);
        click(activity, R.id.btnCalculate);

        TextAnalyzer analyzer = new TextAnalyzer();
        TextAnalyzer.Result result = analyzer.analyze(source);
        assertEquals(String.valueOf(result.characters), text(activity, R.id.tvCharacters));
        assertEquals(
                activity.getString(
                        R.string.history_line,
                        analyzer.toSingleLine(source),
                        result.sentences,
                        result.words,
                        result.characters,
                        result.numbers
                ),
                ((TextView) history(activity).getChildAt(0)).getText().toString()
        );
    }

    @Test
    public void generate_cyclesEverySampleThenWrapsAndClearsError() throws Exception {
        MainActivity activity = launch().get();
        click(activity, R.id.btnCalculate);
        assertNotNull(layout(activity).getError());

        String[] samples = activity.getResources().getStringArray(R.array.sample_sentences);
        assertTrue(samples.length > 1);
        for (int i = 0; i < samples.length; i++) {
            click(activity, R.id.btnGenerate);
            assertEquals(samples[i], input(activity).getText().toString());
            assertEquals(samples[i].length(), input(activity).getSelectionEnd());
            assertNull(layout(activity).getError());
            assertEquals((i + 1) % samples.length, sampleIndex(activity));
        }

        click(activity, R.id.btnGenerate);
        assertEquals(samples[0], input(activity).getText().toString());
        assertEquals(1, sampleIndex(activity));
    }

    @Test
    public void generate_resetsIndexWhenItIsOutsideTheSampleList() throws Exception {
        MainActivity activity = launch().get();
        String first = activity.getResources().getStringArray(R.array.sample_sentences)[0];

        setSampleIndex(activity, -1);
        click(activity, R.id.btnGenerate);
        assertEquals(first, input(activity).getText().toString());
        assertEquals(1, sampleIndex(activity));

        setSampleIndex(activity, 50);
        click(activity, R.id.btnGenerate);
        assertEquals(first, input(activity).getText().toString());
        assertEquals(1, sampleIndex(activity));
    }

    @Test
    public void generate_emptySampleListLeavesTheFieldUntouched() throws Exception {
        MainActivity activity = Robolectric.buildActivity(EmptySampleActivity.class).setup().get();
        assertEquals(0, activity.getResources().getStringArray(R.array.sample_sentences).length);

        input(activity).setText("abc");
        layout(activity).setError("klaida");
        setSampleIndex(activity, 2);

        click(activity, R.id.btnGenerate);

        assertEquals("abc", input(activity).getText().toString());
        assertEquals("klaida", error(activity));
        assertEquals(2, sampleIndex(activity));
    }

    @Test
    public void recreate_restoresHistoryMetricsAndSampleIndex() throws Exception {
        ActivityController<MainActivity> controller = launch();
        MainActivity activity = controller.get();
        input(activity).setText("Labas rytas");
        click(activity, R.id.btnCalculate);
        click(activity, R.id.btnGenerate);
        click(activity, R.id.btnGenerate);
        int indexBeforeRotation = sampleIndex(activity);

        Bundle saved = new Bundle();
        controller.saveInstanceState(saved);
        assertNotNull(saved.getStringArrayList("history"));
        assertEquals(indexBeforeRotation, saved.getInt("sampleIndex"));

        MainActivity restored = controller.recreate().get();
        assertEquals("1", text(restored, R.id.tvSentences));
        assertEquals("2", text(restored, R.id.tvWords));
        assertEquals("11", text(restored, R.id.tvCharacters));
        assertEquals("0", text(restored, R.id.tvNumbers));
        assertEquals(View.GONE, restored.findViewById(R.id.tvHistoryEmpty).getVisibility());
        assertEquals(1, history(restored).getChildCount());
        assertTrue(((TextView) history(restored).getChildAt(0)).getText().toString().contains("Labas rytas"));
        assertEquals(indexBeforeRotation, sampleIndex(restored));
    }

    @Test
    public void restore_missingHistoryKeepsEmptyListAndDefaultMetrics() {
        ActivityController<MainActivity> controller = launch();
        Bundle saved = new Bundle();
        controller.saveInstanceState(saved);
        saved.remove("history");
        saved.remove("sentences");
        saved.remove("words");
        saved.remove("characters");
        saved.remove("numbers");

        MainActivity restored = launch(saved).get();
        assertEquals(0, history(restored).getChildCount());
        assertEquals(View.VISIBLE, restored.findViewById(R.id.tvHistoryEmpty).getVisibility());
        assertEquals(restored.getString(R.string.result_placeholder), text(restored, R.id.tvSentences));
        assertEquals(restored.getString(R.string.result_placeholder), text(restored, R.id.tvWords));
        assertEquals(restored.getString(R.string.result_placeholder), text(restored, R.id.tvCharacters));
        assertEquals(restored.getString(R.string.result_placeholder), text(restored, R.id.tvNumbers));
    }

    @Test
    public void restore_emptySavedHistoryDoesNotCreateRows() {
        ActivityController<MainActivity> controller = launch();
        Bundle saved = new Bundle();
        controller.saveInstanceState(saved);
        assertNotNull(saved.getStringArrayList("history"));
        assertTrue(saved.getStringArrayList("history").isEmpty());

        MainActivity restored = launch(saved).get();
        assertEquals(0, history(restored).getChildCount());
        assertEquals(View.VISIBLE, restored.findViewById(R.id.tvHistoryEmpty).getVisibility());
    }

    @Test
    public void calculate_nullEditableIsRejectedAsEmpty() throws Exception {
        MainActivity activity = launch().get();
        TextInputEditText blank = new TextInputEditText(activity) {
            @Override
            public Editable getText() {
                return null;
            }
        };
        setField(activity, "etInputText", blank);

        click(activity, R.id.btnCalculate);

        assertEquals(activity.getString(R.string.error_empty_input), error(activity));
        assertEquals(0, history(activity).getChildCount());
    }

    @SuppressWarnings("deprecation")
    public static class EmptySampleActivity extends MainActivity {
        private Resources resources;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            setTheme(R.style.Theme_CounterV202610191030);
            super.onCreate(savedInstanceState);
        }

        @Override
        public Resources getResources() {
            Resources base = super.getResources();
            if (resources == null) {
                resources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
                    @Override
                    public String[] getStringArray(int id) throws NotFoundException {
                        if (id == R.array.sample_sentences) {
                            return new String[0];
                        }
                        return base.getStringArray(id);
                    }
                };
            }
            return resources;
        }
    }

    private ActivityController<MainActivity> launch() {
        return Robolectric.buildActivity(MainActivity.class).setup();
    }

    private ActivityController<MainActivity> launch(Bundle state) {
        return Robolectric.buildActivity(MainActivity.class).setup(state);
    }

    private void click(MainActivity activity, int viewId) {
        activity.findViewById(viewId).performClick();
        ShadowLooper.idleMainLooper();
    }

    private TextInputEditText input(MainActivity activity) {
        return activity.findViewById(R.id.etInputText);
    }

    private TextInputLayout layout(MainActivity activity) {
        return activity.findViewById(R.id.inputLayout);
    }

    private LinearLayout history(MainActivity activity) {
        return activity.findViewById(R.id.historyContainer);
    }

    private String text(MainActivity activity, int viewId) {
        return ((TextView) activity.findViewById(viewId)).getText().toString();
    }

    private String error(MainActivity activity) {
        CharSequence value = layout(activity).getError();
        assertNotNull(value);
        return value.toString();
    }

    private TextWatcher textWatcher(TextView view) throws Exception {
        Class<?> type = view.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(view);
                if (value instanceof TextWatcher) {
                    return (TextWatcher) value;
                }
                if (value instanceof List) {
                    for (Object item : (List<?>) value) {
                        if (item instanceof TextWatcher) {
                            return (TextWatcher) item;
                        }
                    }
                }
            }
            type = type.getSuperclass();
        }
        throw new AssertionError("TextWatcher was not registered");
    }

    private int sampleIndex(MainActivity activity) throws Exception {
        Field field = MainActivity.class.getDeclaredField("sampleIndex");
        field.setAccessible(true);
        return field.getInt(activity);
    }

    private void setSampleIndex(MainActivity activity, int value) throws Exception {
        Field field = MainActivity.class.getDeclaredField("sampleIndex");
        field.setAccessible(true);
        field.setInt(activity, value);
    }

    private void setField(MainActivity activity, String name, Object value) throws Exception {
        Field field = MainActivity.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(activity, value);
    }
}
