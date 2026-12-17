package com.example.counterv202610191030;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.view.View;
import android.widget.ScrollView;

import androidx.test.espresso.matcher.BoundedMatcher;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.android.material.textfield.TextInputLayout;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasChildCount;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.withParentIndex;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;

@RunWith(AndroidJUnit4.class)
public class WordCounterUiTest {

    private static final String LABAS_RYTAS = "Labas rytas";
    private static final String RUGSEJO = "Rugsėjo 1 prasidėjo karas. Liūdna";
    private static final String SIANDIEN = "Šiandien graži diena";

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void scenario1_labasRytas_showsFourMetrics() {
        enterAndCalculate(LABAS_RYTAS);
        onView(withId(R.id.etInputText)).check(matches(withText(LABAS_RYTAS)));

        assertMetrics(1, 2, 11, 0);
        onView(historyRow(0, historyLine(LABAS_RYTAS, 1, 2, 11, 0)))
                .check(matches(isDisplayed()));
        onView(withId(R.id.tvHistoryEmpty))
                .check(matches(withEffectiveVisibility(GONE)));
    }

    @Test
    public void scenario2_emptyInput_isRejected() {
        calculate();

        assertValidationStillBlocksCalculation();

        onView(withId(R.id.etInputText)).perform(replaceText("   \t"));
        calculate();
        assertValidationStillBlocksCalculation();

        onView(withId(R.id.etInputText)).perform(replaceText("Labas"));
        onView(withId(R.id.inputLayout)).check(matches(withoutInputError()));
        assertPlaceholders();
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(0)));
        onView(withId(R.id.tvHistoryEmpty)).check(matches(isDisplayed()));
    }

    @Test
    public void scenario3_generateSample_cyclesSentencesAndDoesNotCalculateAlone() {
        calculate();
        onView(withId(R.id.inputLayout)).check(matches(withInputError(errorText())));

        String[] samples = targetContext().getResources().getStringArray(R.array.sample_sentences);
        org.junit.Assert.assertEquals(4, samples.length);
        org.junit.Assert.assertEquals(LABAS_RYTAS, samples[0]);
        org.junit.Assert.assertEquals(RUGSEJO, samples[1]);

        for (String sample : samples) {
            onView(withId(R.id.btnGenerate)).perform(click());
            onView(withId(R.id.etInputText)).check(matches(withText(sample)));
        }
        onView(withId(R.id.inputLayout)).check(matches(withoutInputError()));
        assertPlaceholders();
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(0)));

        onView(withId(R.id.btnGenerate)).perform(click());
        onView(withId(R.id.etInputText)).check(matches(withText(samples[0])));

        calculate();
        assertMetrics(1, 2, 11, 0);
        onView(historyRow(0, historyLine(LABAS_RYTAS, 1, 2, 11, 0)))
                .check(matches(isDisplayed()));
    }

    @Test
    public void scenario4_repeatedCalculation_buildsHistoryInOrder() {
        enterAndCalculate(LABAS_RYTAS);
        enterAndCalculate(RUGSEJO);
        enterAndCalculate(SIANDIEN);
        assertMetrics(1, 3, 20, 0);

        onView(historyRow(0, historyLine(LABAS_RYTAS, 1, 2, 11, 0)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(historyRow(1, historyLine(RUGSEJO, 2, 4, 33, 1)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(historyRow(2, historyLine(SIANDIEN, 1, 3, 20, 0)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(3)));
        onView(withId(R.id.tvHistoryEmpty))
                .check(matches(withEffectiveVisibility(GONE)));
    }

    @Test
    public void scenario5_rotation_keepsResultsAndHistory() {
        enterAndCalculate(LABAS_RYTAS);
        assertMetrics(1, 2, 11, 0);

        rotate(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        assertOrientation(Configuration.ORIENTATION_LANDSCAPE);
        assertRestoredLabasRytas();

        rotate(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        assertOrientation(Configuration.ORIENTATION_PORTRAIT);
        assertRestoredLabasRytas();

        enterAndCalculate(RUGSEJO);
        assertMetrics(2, 4, 33, 1);
        onView(historyRow(0, historyLine(LABAS_RYTAS, 1, 2, 11, 0)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(historyRow(1, historyLine(RUGSEJO, 2, 4, 33, 1)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(2)));
    }

    @Test
    public void scenario6_scroll_reachesBottomHistoryAndControlsStayUsable() {
        StringBuilder longText = new StringBuilder();
        for (int line = 0; line < 24; line++) {
            if (line > 0) {
                longText.append('\n');
            }
            longText.append("aa");
        }
        String text = longText.toString();
        enterAndCalculate(text);
        assertMetrics(1, 24, 71, 0);

        String firstLine = historyLine(text.replace('\n', ' '), 1, 24, 71, 0);
        onView(withText(R.string.label_history)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(historyRow(0, firstLine)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.contentScroll)).perform(swipeUp());
        onView(historyRow(0, firstLine)).perform(scrollTo()).check(matches(withText(firstLine)));
        onView(withId(R.id.contentScroll)).check((view, noView) -> {
            ScrollView scrollView = (ScrollView) view;
            if (scrollView.getScrollY() <= 0) {
                throw new AssertionError(
                        "Apatinė istorija turi būti pasiekiama slenkant. scrollY="
                                + scrollView.getScrollY()
                                + ", childHeight=" + scrollView.getChildAt(0).getHeight()
                                + ", viewport=" + scrollView.getHeight());
            }
        });

        onView(withId(R.id.etInputText)).perform(scrollTo(), replaceText(LABAS_RYTAS));
        calculate();
        assertMetrics(1, 2, 11, 0);
        onView(historyRow(1, historyLine(LABAS_RYTAS, 1, 2, 11, 0)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(2)));
    }

    private void assertRestoredLabasRytas() {
        onView(withId(R.id.etInputText)).check(matches(withText(LABAS_RYTAS)));
        assertMetrics(1, 2, 11, 0);
        onView(historyRow(0, historyLine(LABAS_RYTAS, 1, 2, 11, 0)))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(1)));
    }

    private void assertValidationStillBlocksCalculation() {
        onView(withId(R.id.inputLayout)).check(matches(withInputError(errorText())));
        onView(withText(errorText())).check(matches(isDisplayed()));
        assertPlaceholders();
        onView(withId(R.id.historyContainer)).check(matches(hasChildCount(0)));
        onView(withId(R.id.tvHistoryEmpty))
                .check(matches(allOf(isDisplayed(), withText(R.string.history_empty))));
    }

    private void assertPlaceholders() {
        onView(withId(R.id.tvSentences)).check(matches(withText(R.string.result_placeholder)));
        onView(withId(R.id.tvWords)).check(matches(withText(R.string.result_placeholder)));
        onView(withId(R.id.tvCharacters)).check(matches(withText(R.string.result_placeholder)));
        onView(withId(R.id.tvNumbers)).check(matches(withText(R.string.result_placeholder)));
    }

    private void assertMetrics(int sentences, int words, int characters, int numbers) {
        onView(withId(R.id.tvSentences)).check(matches(withText(String.valueOf(sentences))));
        onView(withId(R.id.tvWords)).check(matches(withText(String.valueOf(words))));
        onView(withId(R.id.tvCharacters)).check(matches(withText(String.valueOf(characters))));
        onView(withId(R.id.tvNumbers)).check(matches(withText(String.valueOf(numbers))));
    }

    private void enterAndCalculate(String text) {
        onView(withId(R.id.etInputText)).perform(scrollTo(), replaceText(text));
        calculate();
    }

    private void calculate() {
        onView(withId(R.id.btnCalculate)).perform(scrollTo(), click());
    }

    private void rotate(int orientation) {
        activityRule.getScenario().onActivity(activity ->
                activity.setRequestedOrientation(orientation));
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private void assertOrientation(int expected) {
        final int[] actual = new int[1];
        activityRule.getScenario().onActivity(activity ->
                actual[0] = activity.getResources().getConfiguration().orientation);
        org.junit.Assert.assertEquals(expected, actual[0]);
    }

    private static Matcher<View> historyRow(int index, String text) {
        return allOf(
                withParent(withId(R.id.historyContainer)),
                withParentIndex(index),
                withText(text)
        );
    }

    private static String historyLine(String text, int sentences, int words, int characters, int numbers) {
        return targetContext().getString(R.string.history_line, text, sentences, words, characters, numbers);
    }

    private static String errorText() {
        return targetContext().getString(R.string.error_empty_input);
    }

    private static android.content.Context targetContext() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    private static Matcher<View> withInputError(String expected) {
        return new BoundedMatcher<View, TextInputLayout>(TextInputLayout.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("error text " + expected);
            }

            @Override
            protected boolean matchesSafely(TextInputLayout layout) {
                CharSequence error = layout.getError();
                return error != null && expected.contentEquals(error);
            }
        };
    }

    private static Matcher<View> withoutInputError() {
        return new BoundedMatcher<View, TextInputLayout>(TextInputLayout.class) {
            @Override
            public void describeTo(Description description) {
                description.appendText("no input error");
            }

            @Override
            protected boolean matchesSafely(TextInputLayout layout) {
                return layout.getError() == null;
            }
        };
    }
}
