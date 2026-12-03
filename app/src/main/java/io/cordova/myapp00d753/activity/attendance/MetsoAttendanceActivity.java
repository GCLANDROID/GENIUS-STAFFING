package io.cordova.myapp00d753.activity.attendance;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;

import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.cordova.myapp00d753.R;

import io.cordova.myapp00d753.Retrofit.RetrofitClient;
import io.cordova.myapp00d753.activity.EmployeeDashBoardActivity;
import io.cordova.myapp00d753.activity.NEW.NEW_AttendanceMarkingActivity;
import io.cordova.myapp00d753.activity.NewLoginTwoActivity;
import io.cordova.myapp00d753.activity.NewUserDashboardActivity;
import io.cordova.myapp00d753.activity.metso.adapter.LocationSpinnerAdapter;
import io.cordova.myapp00d753.activity.metso.adapter.ShiftSpinnerAdapter;
import io.cordova.myapp00d753.activity.metso.model.LocationSpinnerModel;
import io.cordova.myapp00d753.activity.metso.model.MetsoLocationModel;
import io.cordova.myapp00d753.activity.metso.model.MetsoShiftModel;
import io.cordova.myapp00d753.activity.metso.model.ShiftSpinnerModel;
import io.cordova.myapp00d753.utility.AppData;
import io.cordova.myapp00d753.utility.GPSTracker;
import io.cordova.myapp00d753.utility.Pref;
import io.cordova.myapp00d753.utility.ShowDialog;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.http.Query;

public class MetsoAttendanceActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, LocationListener {
    private static final String TAG = "MetsoAttendanceActivity";
    private final static int CONNECTION_FAILURE_RESOLUTION_REQUEST = 9000;
    FusedLocationProviderClient fusedLocationProviderClient;
    GoogleApiClient mGoogleClient;
    private LocationRequest mLocationRequest;
    SupportMapFragment smf;
    AlertDialog shiftLocationAlertDialog;
    AlertDialog alerDialog1;
    public static final int MY_PERMISSIONS_REQUEST_LOCATION = 0;
    private Dialog shiftAndLocationDialog;
    AppCompatButton btnSubmit;
    ShiftSpinnerAdapter shiftSpinnerAdapter;
    LocationSpinnerAdapter locationSpinnerAdapter;
    ArrayList<ShiftSpinnerModel> shiftList;
    ArrayList<MetsoShiftModel> metsoShiftList;
    ArrayList<LocationSpinnerModel> locationList;
    ArrayAdapter<String> shiftListAdapter;
    ArrayList<String> stringsShiftList;
    String latitude = "", longitude = "", currentAddresses = "", ClientID = "", Shiftid = "", Siteid = "", MasterID = "";
    TextView txtCurrentLocation;
    ImageView imgBack;
    double currentLatitude, currentLongitude;
    Pref pref;
    LatLng latLng;

    private GoogleMap mMap;
    ArrayList<MetsoLocationModel> metsoLocationArrayList;
    ProgressDialog progressDialog;
    //LocationManager locationManager;
    private LocationCallback locationCallback;
    GPSTracker gps;
    LocationListener locationListener;
    String address1;
    String address = "N/A";
    LinearLayout llLoading, llSubmit;
    TextView tvTimer;
    AlertDialog alertDialog;
    private static final int REQUEST_PHONE_STATE = 1;
    String phoneNumber;
    ImageView imgHome;
    CardView cvAddress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_metso_attendance);
        intiView();
        settingToGetLocation();
        //buildGoogleApiClient();
        //getLocations();

        getMetsoShift();

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openShiftAndLocationPopup();
                //openShiftAndLocationPopup2();
            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void getMetsoShift() {
        progressDialog.show();
        /*Call<JsonObject> call = RetrofitClient
                .getInstance()
                .getApi()
                .GetMetsoAttendanceData("2", ClientID, "0000");

        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                Log.e(TAG, "onResponse: " + new Gson().toJson(response.body()));
                try {
                    JSONObject object = new JSONObject(String.valueOf(response.body()));
                    if (object.getBoolean("responseStatus") == true) {
                        JSONArray jsonArray = object.getJSONArray("responseData");
                        metsoShiftList = new ArrayList<>();
                        metsoShiftList.add(new MetsoShiftModel(0, "Select Shift"));
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject objectResponse = jsonArray.getJSONObject(i);
                            MetsoShiftModel metsoLocationModel = new MetsoShiftModel(objectResponse.getLong("WorkingShiftID"),
                                    objectResponse.getString("Column1"));
                            metsoShiftList.add(metsoLocationModel);
                        }

                        shiftSpinnerAdapter = new ShiftSpinnerAdapter(MetsoAttendanceActivity.this, metsoShiftList);

                        getMetsoLocationData();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {

            }
        });*/

        AndroidNetworking.get(AppData.Metso_Attendance_Data)
                .addQueryParameter("Mode", "2")
                .addQueryParameter("CompanyID", ClientID)
                .addQueryParameter("SecurityCode", pref.getSecurityCode())
                .addHeaders("Authorization", "Bearer " + pref.getAccessToken())
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if(responseStatus){
                            JSONArray jsonArray = job1.optJSONArray("responseData");
                            metsoShiftList = new ArrayList<>();
                            metsoShiftList.add(new MetsoShiftModel(0, "Select Shift"));
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject objectResponse = jsonArray.optJSONObject(i);
                                MetsoShiftModel metsoLocationModel = new MetsoShiftModel(objectResponse.optLong("WorkingShiftID"),
                                        objectResponse.optString("Column1"));
                                metsoShiftList.add(metsoLocationModel);
                            }

                            shiftSpinnerAdapter = new ShiftSpinnerAdapter(MetsoAttendanceActivity.this, metsoShiftList);

                            getMetsoLocationData();
                        }
                    }

                    @Override
                    public void onError(ANError error) {
                        if (error.getErrorCode()==401){
                            Toast.makeText(MetsoAttendanceActivity.this, "Session expired, please login", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MetsoAttendanceActivity.this, NewLoginTwoActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        }
                    }
                });

    }

    private void getMetsoLocationData() {
        Log.e(TAG, "ClientID: " + ClientID);
        /*Call<JsonObject> call = RetrofitClient
                .getInstance()
                .getApi()
                .GetMetsoAttendanceData("1", ClientID, "0000");

        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                Log.e(TAG, "onResponse: Location: " + new Gson().toJson(response.body()));
                try {
                    JSONObject object = new JSONObject(String.valueOf(response.body()));
                    if (object.getBoolean("responseStatus") == true) {
                        JSONArray jsonArray = object.getJSONArray("responseData");
                        metsoLocationArrayList = new ArrayList<>();
                        metsoLocationArrayList.add(new MetsoLocationModel(0, "Select Location"));
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject objectResponse = jsonArray.getJSONObject(i);
                            MetsoLocationModel metsoLocationModel = new MetsoLocationModel(objectResponse.getInt("Siteid"),
                                    (String) objectResponse.getString("SiteName"));
                            metsoLocationArrayList.add(metsoLocationModel);
                        }
                        Log.e(TAG, "onResponse: SIZE: " + metsoLocationArrayList.size());
                        locationSpinnerAdapter = new LocationSpinnerAdapter(MetsoAttendanceActivity.this, metsoLocationArrayList);

                        progressDialog.cancel();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });*/

        AndroidNetworking.get(AppData.Metso_Attendance_Data)
                .addQueryParameter("Mode", "1")
                .addQueryParameter("CompanyID", ClientID)
                .addQueryParameter("SecurityCode", pref.getSecurityCode())
                .addHeaders("Authorization", "Bearer " + pref.getAccessToken())
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        JSONObject job1 = response;
                        String responseText = job1.optString("responseText");
                        boolean responseStatus = job1.optBoolean("responseStatus");
                        if(responseStatus){
                            JSONArray jsonArray = job1.optJSONArray("responseData");
                            metsoLocationArrayList = new ArrayList<>();
                            metsoLocationArrayList.add(new MetsoLocationModel(0, "Select Location"));
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject objectResponse = jsonArray.optJSONObject(i);
                                MetsoLocationModel metsoLocationModel = new MetsoLocationModel(objectResponse.optInt("Siteid"),
                                        (String) objectResponse.optString("SiteName"));
                                metsoLocationArrayList.add(metsoLocationModel);
                            }
                            Log.e(TAG, "onResponse: SIZE: " + metsoLocationArrayList.size());
                            locationSpinnerAdapter = new LocationSpinnerAdapter(MetsoAttendanceActivity.this, metsoLocationArrayList);

                            progressDialog.cancel();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        if (anError.getErrorCode()==401){
                            Toast.makeText(MetsoAttendanceActivity.this, "Session expired, please login", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MetsoAttendanceActivity.this, NewLoginTwoActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        }
                    }
                });
    }

    private void openShiftAndLocationPopup2() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(MetsoAttendanceActivity.this, R.style.CustomDialogNew2);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.shift_location_popup, null);
        dialogBuilder.setView(dialogView);


        shiftLocationAlertDialog = dialogBuilder.create();
        shiftLocationAlertDialog.setCancelable(true);
        Window window = shiftLocationAlertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.NO_GRAVITY);
        shiftLocationAlertDialog.show();
    }

    private void intiView() {
        mLocationRequest = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(10 * 1000)        // 10 seconds, in milliseconds
                .setFastestInterval(1 * 1000); // 1 second, in milliseconds
        //locationListener = (LocationListener) new MyLocationListener();
        /*LocationListener locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                // Handle location updates
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
            }

            // Other methods of LocationListener
        };

        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, MIN_TIME_BETWEEN_UPDATES, MIN_DISTANCE_CHANGE_FOR_UPDATES, locationListener);*/
        llLoading = findViewById(R.id.llLoading);
        llSubmit = findViewById(R.id.llSubmit);
        tvTimer = findViewById(R.id.tvTimer);
        btnSubmit = findViewById(R.id.btnSubmit);
        txtCurrentLocation = findViewById(R.id.txtCurrentLocation);
        imgBack = findViewById(R.id.imgBack);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        imgHome=(ImageView)findViewById(R.id.imgHome);
        cvAddress = (CardView) findViewById(R.id.cvAddress);
        //smf = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.fmGoogleMaps);
        //smf.getMapAsync(this);

        pref = new Pref(MetsoAttendanceActivity.this);
        ClientID = pref.getEmpClintId();
        MasterID = pref.getMasterId();

        progressDialog = new ProgressDialog(MetsoAttendanceActivity.this);
        progressDialog.setMessage("Loading...");
        progressDialog.setCancelable(false);
        phoneNumber=getAndroidID(MetsoAttendanceActivity.this);

        JSONObject obj = new JSONObject();
        try {
            obj.put("CompanyID", pref.getEmpClintId());
            obj.put("EmployeeID", pref.getEmpId());
            obj.put("IMEINo", phoneNumber);
            obj.put("Action", 1);
            obj.put("Username", "A");
            obj.put("SecurityCode", pref.getSecurityCode());
            savedeviceID(obj);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        imgHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MetsoAttendanceActivity.this, NewUserDashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void settingToGetLocation() {
        mGoogleClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();

        mLocationRequest = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(10 * 1000)        // 10 seconds, in milliseconds
                .setFastestInterval(1 * 1000);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fmGoogleMaps);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void openShiftAndLocationPopup() {
        shiftAndLocationDialog = new Dialog(MetsoAttendanceActivity.this);
        shiftAndLocationDialog.setContentView(R.layout.shift_location_popup);
        shiftAndLocationDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shiftAndLocationDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        LinearLayout lnCancel = shiftAndLocationDialog.findViewById(R.id.lnCancel);
        TextView txtSelectShift = shiftAndLocationDialog.findViewById(R.id.txtSelectShift);
        TextView txtSelectLocation = shiftAndLocationDialog.findViewById(R.id.txtSelectLocation);
        TextView txtErrorShift = shiftAndLocationDialog.findViewById(R.id.txtErrorShift);
        TextView txtErrorLocation = shiftAndLocationDialog.findViewById(R.id.txtErrorLocation);
        Spinner spShift = shiftAndLocationDialog.findViewById(R.id.spShift);
        Spinner spLocation = shiftAndLocationDialog.findViewById(R.id.spLocation);
        AppCompatButton btnMarkedYourAttendance = shiftAndLocationDialog.findViewById(R.id.btnMarkedYourAttendance);

        spShift.setAdapter(shiftSpinnerAdapter);
        spShift.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                MetsoShiftModel clickedItem = (MetsoShiftModel) adapterView.getItemAtPosition(i);
                if (!clickedItem.getColumn1().equals("Select Shift")) {
                    txtSelectShift.setText(clickedItem.getColumn1());
                    Shiftid = String.valueOf(clickedItem.getWorkingShiftID());
                    txtErrorShift.setVisibility(View.GONE);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spLocation.setAdapter(locationSpinnerAdapter);
        spLocation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                MetsoLocationModel clickedItem = (MetsoLocationModel) adapterView.getItemAtPosition(i);
                if (!clickedItem.getSiteName().equals("Select Location")) {
                    txtSelectLocation.setText(clickedItem.getSiteName());
                    Siteid = String.valueOf(clickedItem.getSiteid());
                    txtErrorLocation.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        txtSelectShift.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                spShift.performClick();
            }
        });

        txtSelectLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                spLocation.performClick();
            }
        });

        lnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shiftAndLocationDialog.cancel();
            }
        });

        btnMarkedYourAttendance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (txtSelectShift.getText().toString().trim().isEmpty()) {
                    txtErrorShift.setVisibility(View.VISIBLE);
                } else if (txtSelectLocation.getText().toString().trim().isEmpty()) {
                    txtErrorLocation.setVisibility(View.VISIBLE);
                } else {
                    txtErrorLocation.setVisibility(View.GONE);
                    submitAttendance();
                }
            }
        });

        Window window = shiftAndLocationDialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.NO_GRAVITY;
        shiftAndLocationDialog.setCancelable(false);
        shiftAndLocationDialog.show();
    }

    private void submitAttendance() {
        progressDialog.show();
        Log.e(TAG, "submitAttendance: AEMEmployeeID: " + pref.getEmpId()
                + "\nAddress: " + address
                + "\nShiftid: " + Shiftid
                + "\nSiteid: " + Siteid
                + "\nLongitude: " + longitude
                + "\nLatitude: " + latitude
                + "\nSecurityCode: " + pref.getSecurityCode()
        );


        /* //TODO: Also working
        RequestBody AEMEmployeeID = RequestBody.create(MasterID, MediaType.parse("text/plain"));
        RequestBody mShiftid = RequestBody.create(Shiftid, MediaType.parse("text/plain"));
        RequestBody mSiteid = RequestBody.create(Siteid, MediaType.parse("text/plain"));
        RequestBody mLatitude = RequestBody.create(latitude,MediaType.parse("text/plain"));
        RequestBody mLongitude = RequestBody.create(longitude,MediaType.parse("text/plain"));
        RequestBody mCurrentAddresses = RequestBody.create(currentAddresses,MediaType.parse("text/plain"));
        RequestBody mSecurityCode = RequestBody.create("0000",MediaType.parse("text/plain"));


        Call<JsonObject> call = RetrofitClient
                .getInstance()
                .getApi()
                .MetsoAttendancePunch(AEMEmployeeID,mCurrentAddresses,mShiftid,mSiteid,mLongitude,mLatitude,mSecurityCode);

        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                Log.e(TAG, "onResponse: Attendance Submit: "+new Gson().toJson(response.body()));
                progressDialog.cancel();
                try {
                    JSONObject object = new JSONObject(String.valueOf(response.body()));
                    if (object.getBoolean("responseStatus") == true){
                        shiftAndLocationDialog.cancel();

                        successAlert(object.getString("responseText"));
                        //Toast.makeText(MetsoAttendanceActivity.this, object.getString("responseText"), Toast.LENGTH_SHORT).show();
                    } else {
                        progressDialog.cancel();
                        Toast.makeText(MetsoAttendanceActivity.this, "Attendance not updated", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Log.e(TAG, "METSO_ATTENDANCE_SUBMIT_onFailure: "+t.getMessage());
                progressDialog.cancel();
            }
        });*/


        AndroidNetworking.upload(AppData.newv2url + "gcl_post_attedanceGeofenceMetso/PostFormData")
                .addMultipartParameter("AEMEmployeeID", pref.getEmpId())
                .addMultipartParameter("Address", address)
                .addMultipartParameter("Shiftid", Shiftid)
                .addMultipartParameter("Siteid", Siteid)
                .addMultipartParameter("Longitude", longitude)
                .addMultipartParameter("Latitude", latitude)
                .addMultipartParameter("SecurityCode", pref.getSecurityCode())
                .addHeaders("Authorization", "Bearer "+pref.getAccessToken())
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.e(TAG, "onResponse: SUCCESS: " + response);
                        progressDialog.cancel();
                        try {
                            JSONObject object = new JSONObject(String.valueOf(response));
                            if (object.getBoolean("responseStatus") == true) {
                                shiftAndLocationDialog.cancel();
                                successAlert(object.getString("responseText"));
                            } else {
                                progressDialog.cancel();
                                Toast.makeText(MetsoAttendanceActivity.this, object.getString("responseText"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError error) {
                        Log.e(TAG, "onResponse: onError: " + error);
                        progressDialog.cancel();
                        if (error.getErrorCode()==401){
                            Toast.makeText(MetsoAttendanceActivity.this, "Session expired, please login", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MetsoAttendanceActivity.this, NewLoginTwoActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        }
                    }
                });
    }

    private void successAlert(String message) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(MetsoAttendanceActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.dialog_success, null);
        dialogBuilder.setView(dialogView);
        TextView tvInvalidDate = (TextView) dialogView.findViewById(R.id.tvSuccess);
        /*if (addflag == 1) {
            tvInvalidDate.setText("Your attendnace has been saved successfully");
        } else {
            tvInvalidDate.setText("Your attendnace has been saved successfully");
        }*/
        tvInvalidDate.setText(message);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alerDialog1.dismiss();
                //Intent intent = new Intent(MetsoAttendanceActivity.this, AttendanceReportActivity.class);
                Intent intent = new Intent(MetsoAttendanceActivity.this, MetsoAttendanceReportActivity.class);
                startActivity(intent);
                finish();
            }
        });

        alerDialog1 = dialogBuilder.create();
        alerDialog1.setCancelable(false);
        Window window = alerDialog1.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alerDialog1.show();
    }

    private void getLocations() {
        //progressDialog.show();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        Task<Location> task = fusedLocationProviderClient.getLastLocation();
        task.addOnSuccessListener(new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                smf.getMapAsync(new OnMapReadyCallback() {
                    @Override
                    public void onMapReady(@NonNull GoogleMap googleMap) {
                        Location location = task.getResult();
                        if (location != null) {
                            try {
                                /**------- Code use for marker in map ------*/
                                Log.e(TAG, "onMapReady: getLatitude: " + location.getLatitude());
                                Log.e(TAG, "onMapReady: getLongitude: " + location.getLongitude());
                                LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                                MarkerOptions markerOptions = new MarkerOptions().position(latLng).title("My current location!!");
                                googleMap.addMarker(markerOptions);
                                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 17));

                                /**------- Code use for getting current address and showing address -------*/
                                Geocoder geocoder = new Geocoder(MetsoAttendanceActivity.this, Locale.getDefault());
                                List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                                latitude = String.valueOf(addresses.get(0).getLatitude());
                                longitude = String.valueOf(addresses.get(0).getLongitude());
                                Log.e(TAG, "onComplete: Latitude: " + latitude + " Longitude: " + longitude);
                                Log.e(TAG, "onComplete: Address: " + addresses.get(0).getAddressLine(0));
                                currentAddresses = addresses.get(0).getAddressLine(0);

                                txtCurrentLocation.setText(addresses.get(0).getAddressLine(0));


                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        } else {
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    getLocations();
                                }
                            }, 2000);
                            Log.e(TAG, "onMapReady: Error");
                        }
                    }
                });
            }
        });
    }


    protected synchronized void buildGoogleApiClient() {
        mGoogleClient = new GoogleApiClient.Builder(MetsoAttendanceActivity.this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API)
                .build();
        mGoogleClient.connect();
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
        if (ContextCompat.checkSelfPermission(MetsoAttendanceActivity.this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            @SuppressLint("MissingPermission") Location location = LocationServices.FusedLocationApi.getLastLocation(mGoogleClient);
            if (location == null) {
                LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleClient, mLocationRequest, this);
            } else {
                handleNewLocation(location);
            }
        }
    }

    private void handleNewLocation(Location location) {
        Log.e(TAG, "Imporent: " + location.toString());
        Log.e(TAG, "currentLongitude: Latitude: " + location.getLatitude() + " Longitude: " + location.getLongitude());
        currentLatitude = location.getLatitude();
        latitude = String.valueOf(location.getLatitude());

        currentLongitude = location.getLongitude();
        longitude = String.valueOf(location.getLongitude());


        latLng = new LatLng(currentLatitude, currentLongitude);
        address = getCompleteAddressString(currentLatitude, currentLongitude);
        address1 = address.replaceAll("\\s+", "");

        //txtCurrentLocation.setText(addresses.get(0).getAddressLine(0));

        MarkerOptions options = new MarkerOptions()
                .position(latLng)
                .title(address)
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.location_icon_5));
        txtCurrentLocation.setText(address);

        if (llLoading.getVisibility() == View.VISIBLE) {
            llLoading.setVisibility(View.GONE);
            llSubmit.setVisibility(View.VISIBLE);
            cvAddress.setVisibility(View.VISIBLE);
            startTimer();
        }

        CameraPosition cameraPosition = new CameraPosition.Builder()
                .target(latLng)      // Sets the center of the map to location user
                .zoom(16)                   // Sets the zoom
                .bearing(90)                // Sets the orientation of the camera to east
                .tilt(0)                   // Sets the tilt of the camera to 30 degrees
                .build();

        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));
        mMap.addMarker(options);
    }

    private void startTimer() {
        int timerInMillis = 120 * 1000;
        CountDownTimer countDownTimer = new CountDownTimer(timerInMillis, 1000) {
            @Override
            public void onTick(long l) {
                long seconds = l / 1000;
                long hours = seconds / 3600;
                seconds %= 3600;
                long minutes = seconds / 60;
                seconds %= 60;

                String timeFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                tvTimer.setText(timeFormatted);
            }

            @Override
            public void onFinish() {
                finish();
            }
        };

        countDownTimer.start();
    }

    @Override
    public void onConnectionSuspended(int i) {
        if (ContextCompat.checkSelfPermission(MetsoAttendanceActivity.this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            Location location = LocationServices.FusedLocationApi.getLastLocation(mGoogleClient);
            if (location == null) {
                LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleClient, mLocationRequest, this);
            } else {
                handleNewLocation(location);
            }
        }
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        if (connectionResult.hasResolution()) {
            try {
                // Start an Activity that tries to resolve the error
                connectionResult.startResolutionForResult(MetsoAttendanceActivity.this, CONNECTION_FAILURE_RESOLUTION_REQUEST);
                /*
                 * Thrown if Google Play services canceled the original
                 * PendingIntent
                 */
            } catch (IntentSender.SendIntentException e) {
                // Log the error
                e.printStackTrace();
            }
        } else {
            /*
             * If no resolution is available, display a dialog to the
             * user with the error.
             */
            Log.i(TAG, "Location services connection failed with code " + connectionResult.getErrorCode());
        }
    }

    @Override
    public void onLocationChanged(Location location) {

        handleNewLocation(location);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setRotateGesturesEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setZoomControlsEnabled(false);
        mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(MetsoAttendanceActivity.this,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                //Location Permission already granted
                buildGoogleApiClient();
                mMap.setMyLocationEnabled(true);
            } else {
                //Request Location Permission
                checkLocationPermission();
            }
        } else {
            buildGoogleApiClient();
            mMap.setMyLocationEnabled(true);
        }
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(MetsoAttendanceActivity.this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(MetsoAttendanceActivity.this,
                    Manifest.permission.ACCESS_FINE_LOCATION)) {

                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
                new AlertDialog.Builder(MetsoAttendanceActivity.this)
                        .setTitle("Location Permission Needed")
                        .setMessage("This app needs the Location permission, please accept to use location functionality")
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                //Prompt the user once explanation has been shown
                                ActivityCompat.requestPermissions(MetsoAttendanceActivity.this,
                                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                                        MY_PERMISSIONS_REQUEST_LOCATION);
                            }
                        })
                        .create()
                        .show();


            } else {
                // No explanation needed, we can request the permission.
                ActivityCompat.requestPermissions(MetsoAttendanceActivity.this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        MY_PERMISSIONS_REQUEST_LOCATION);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {

            // other 'case' lines to check for other
            // permissions this app might request
            case MY_PERMISSIONS_REQUEST_LOCATION: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    // permission was granted, yay! Do the
                    // location-related task you need to do.
                    if (ContextCompat.checkSelfPermission(MetsoAttendanceActivity.this,
                            Manifest.permission.ACCESS_FINE_LOCATION)
                            == PackageManager.PERMISSION_GRANTED) {

                        if (mGoogleClient == null) {
                            buildGoogleApiClient();
                        }
                        mMap.setMyLocationEnabled(true);
                    }
                } else {

                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    Toast.makeText(MetsoAttendanceActivity.this, "permission denied", Toast.LENGTH_LONG).show();
                }
                return;
            }

            // other 'case' lines to check for other
            // permissions this app might request
        }
    }
/*
    @Override
    protected void onStart() {
        super.onStart();
        if(this.mGoogleClient != null){
            this.mGoogleClient.connect();
        }
    }*/

    @Override
    public void onPause() {
        super.onPause();
        // mapView.onPause();
        //finish();
        Log.e(TAG, "Called: onPause");
        if (mGoogleClient.isConnected()) {
            LocationServices.FusedLocationApi.removeLocationUpdates(mGoogleClient, this);
            mGoogleClient.disconnect();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.e(TAG, "Called: onStop");
        finish();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.e(TAG, "called: onRestart");
    }

    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null) {
                Address returnedAddress = addresses.get(0);
                StringBuilder strReturnedAddress = new StringBuilder("");

                for (int i = 0; i <= returnedAddress.getMaxAddressLineIndex(); i++) {
                    strReturnedAddress.append(returnedAddress.getAddressLine(i)).append("\n");
                }
                strAdd = strReturnedAddress.toString();
                Log.w("My Current ", strReturnedAddress.toString());
            } else {
                Log.w("My Current", "No Address returned!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.w("My Current", "Canont get Address!");
        }
        return strAdd;
    }


    private void savedeviceID(JSONObject jsonObject) {
        ProgressDialog pd = new ProgressDialog(MetsoAttendanceActivity.this);
        pd.setCancelable(false);
        pd.setMessage("Loading");
        pd.show();
        AndroidNetworking.post(AppData.newv2url + "Attendance/SaveIMEITrackingDetails")
                .addJSONObjectBody(jsonObject)
                .addHeaders("Authorization", "Bearer " + pref.getAccessToken())
                .setTag("uploadTest")
                .setPriority(Priority.HIGH)
                .build()

                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {


                        JSONObject job1 = response;
                        Log.e("response12", "@@@@@@" + job1);
                        pd.dismiss();

                        int Response_Code = job1.optInt("Response_Code");
                        String Response_Message = job1.optString("Response_Message");
                        if (Response_Code == 101) {

                        } else {

                            //shoeErrorDialog(Response_Message);
                            ShowDialog.showAlertDialog(MetsoAttendanceActivity.this, Response_Message,
                                    new ShowDialog.ResultListener() {
                                @Override
                                public void onSuccess() {
                                    finish();
                                }
                            });



                        }
                    }

                    @Override
                    public void onError(ANError error) {
                        pd.dismiss();


                    }
                });
    }


    private void shoeErrorDialog(String msg) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(MetsoAttendanceActivity.this, R.style.CustomDialogNew);
        LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View dialogView = inflater.inflate(R.layout.dialog_alerts, null);
        dialogBuilder.setView(dialogView);
        Button btnOk = (Button) dialogView.findViewById(R.id.btnOk);
        TextView tvSuccess = (TextView) dialogView.findViewById(R.id.tvSuccess);
        tvSuccess.setText(msg);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog.dismiss();
                onBackPressed();
            }
        });
        alertDialog = dialogBuilder.create();
        alertDialog.setCancelable(false);
        Window window = alertDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);
        alertDialog.show();


    }





    public static String getAndroidID(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }







}