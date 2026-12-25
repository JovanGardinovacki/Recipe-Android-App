package com.team10.recipes.ui.recipe;

import android.content.Context;

import androidx.annotation.Nullable;

import com.team10.recipes.R;
import com.team10.recipes.data.model.PrepType;
import com.team10.recipes.data.model.RecipeIngredient;
import com.team10.recipes.data.model.Unit;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

// Turns model values into display text
public class RecipeLabels {

    private static final DecimalFormat QUANTITY_FORMAT =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));

    private RecipeLabels() {
    }

    public static String formatQuantity(double quantity) {
        return QUANTITY_FORMAT.format(quantity);
    }

    public static String unit(Context context, @Nullable Unit unit) {
        if (unit == null) {
            return "";
        }
        int resId;
        switch (unit) {
            case GRAM:
                resId = R.string.unit_gram;
                break;
            case KILOGRAM:
                resId = R.string.unit_kilogram;
                break;
            case MILLILITER:
                resId = R.string.unit_milliliter;
                break;
            case LITER:
                resId = R.string.unit_liter;
                break;
            case PIECE:
                resId = R.string.unit_piece;
                break;
            case TABLESPOON:
                resId = R.string.unit_tablespoon;
                break;
            case TEASPOON:
                resId = R.string.unit_teaspoon;
                break;
            case PINCH:
                resId = R.string.unit_pinch;
                break;
            default:
                return "";
        }
        return context.getString(resId);
    }

    public static String prepType(Context context, @Nullable PrepType type) {
        if (type == null) {
            return "";
        }
        int resId;
        switch (type) {
            case BOILING:
                resId = R.string.prep_boiling;
                break;
            case BAKING:
                resId = R.string.prep_baking;
                break;
            case FRYING:
                resId = R.string.prep_frying;
                break;
            case STEWING:
                resId = R.string.prep_stewing;
                break;
            case GRILLING:
                resId = R.string.prep_grilling;
                break;
            case BREADING:
                resId = R.string.prep_breading;
                break;
            case STEAMING:
                resId = R.string.prep_steaming;
                break;
            case NO_HEAT:
                resId = R.string.prep_no_heat;
                break;
            default:
                resId = R.string.prep_other;
        }
        return context.getString(resId);
    }

    // "500 g Flour", or just "Salt" when there is no quantity
    public static String ingredientLine(Context context, RecipeIngredient ingredient) {
        StringBuilder sb = new StringBuilder();
        if (ingredient.getQuantity() != null) {
            sb.append(formatQuantity(ingredient.getQuantity())).append(' ');
            String unit = unit(context, ingredient.getUnit());
            if (!unit.isEmpty()) {
                sb.append(unit).append(' ');
            }
        }
        sb.append(ingredient.getIngredientName());
        return sb.toString();
    }
}