package com.example.listycitylab3;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;


public class MainActivity extends AppCompatActivity implements AddCityFragment.AddCityDialogListener {
    private ArrayList<City> dataList;
    private ListView cityList;
    private CityArrayAdapter cityAdapter;
    private int selectedPosition = -1; // -1 = add mode

    private FirebaseFirestore db;

    private CollectionReference citiesRef;


    @Override
    public void addCity(City city) {
        if (selectedPosition >= 0) {
            dataList.set(selectedPosition, city);
            selectedPosition = -1;
        }
        else {
            cityAdapter.add(city);
        }
        cityAdapter.notifyDataSetChanged();

        DocumentReference docRef = citiesRef.document(city.getName());
        docRef.set(city);
    }

    private void deleteCity(City city) {
        dataList.remove(city);
        cityAdapter.notifyDataSetChanged();
        citiesRef.document(city.getName()).delete();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dataList = new ArrayList<>();

        cityList = findViewById(R.id.city_list);
        cityAdapter = new CityArrayAdapter(this, dataList);
        cityList.setAdapter(cityAdapter);

        FloatingActionButton fab = findViewById(R.id.button_add_city);
        fab.setOnClickListener(v -> {
            selectedPosition = -1;
            new AddCityFragment().show(getSupportFragmentManager(), "Add City");
        });

        cityList.setOnItemLongClickListener((parent, view, position, id) -> {
            City city = dataList.get(position);
            deleteCity(city);
            return true;
        });

        cityList.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            City clickedCity = dataList.get(position);

            // Use newInstance to pass the existing city data
            AddCityFragment fragment = AddCityFragment.newInstance(clickedCity);
            fragment.show(getSupportFragmentManager(), "Edit City");
        });

        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");

        citiesRef.addSnapshotListener((QuerySnapshot value, FirebaseFirestoreException error) -> {
            if (error != null){
                Log.e("Firestore", error.toString());
            }
            if (value != null){
                dataList.clear();
                for (QueryDocumentSnapshot snapshot : value){
                    String name = snapshot.getString("name");
                    String province = snapshot.getString("province");

                    dataList.add(new City(name, province));
                }
                cityAdapter.notifyDataSetChanged();
            }
        });
    }
}
