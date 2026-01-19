package com.example.akentev_p_v_language;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        Fragment DictionaryFragment = new DictionaryFragment();
        Fragment TestFragment = new TestFragment();
        Fragment PlusFragment = new PlusFragment();

        setCurrentFragment(DictionaryFragment);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {

            int id =item.getItemId();

            if (id==R.id.book1){
                setCurrentFragment(DictionaryFragment);}
            else if (id==R.id.test){
                setCurrentFragment(TestFragment);}
            else if (id==R.id.plus) {
                setCurrentFragment(PlusFragment);
            }
            return true;
        });
    }

    private void setCurrentFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.flFragment, fragment)
                .commit();
    }
}