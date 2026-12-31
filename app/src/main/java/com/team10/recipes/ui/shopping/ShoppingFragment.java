package com.team10.recipes.ui.shopping;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.team10.recipes.R;

// "Lists" tab in the bottom navigation: pantry, shopping lists and archive
public class ShoppingFragment extends Fragment {

    public ShoppingFragment() {
        super(R.layout.fragment_shopping);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TabLayout tabs = view.findViewById(R.id.tabs);
        ViewPager2 pager = view.findViewById(R.id.pager);

        pager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 1:
                        return new ShoppingListsFragment();
                    case 2:
                        return new ShoppingArchiveFragment();
                    default:
                        return new PantryFragment();
                }
            }

            @Override
            public int getItemCount() {
                return 3;
            }
        });

        int[] titles = {R.string.tab_pantry, R.string.tab_shopping_lists, R.string.tab_archive};
        new TabLayoutMediator(tabs, pager, (tab, position) -> tab.setText(titles[position])).attach();
    }
}