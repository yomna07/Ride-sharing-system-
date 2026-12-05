

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystemBonus implements IRideSharingSystem {
     private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    private IBST<Integer, IRide> ridesById;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    int nextRideId;
    
  ///////////////////////////////////////////////////////////////////////////


public RideSharingSystemBonus() {
        ridersById = new BST<Integer, IRider>();
        ridersByName = new BST<String, IBST<Integer, IRider>>();
        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();
	   ridesById = new BST<Integer, IRide>();
         ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
        ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();
        driversById = new BST<Integer, IDriver>();
        driversByPlate = new BST<String, IDriver>();
        driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();
        nextRideId = 1;
    }


	
//////////////////////////////////////////////////////////

private <K extends Comparable<K>, T> void addToIndex(IBST<K, IBST<Integer, T>> index, K key,  int id, T obj) {
        if (index.findKey(key)) {
            index.retrieve().insert(id, obj);
        } else {
            IBST<Integer, T> group = new BST<Integer, T>();
            group.insert(id, obj);
            index.insert(key, group);
        }
    }

	
//////////////////////////////////////////////////////////


private <K extends Comparable<K>, T> void removeFromIndex(IBST<K, IBST<Integer, T>> index,
                                                              K key, int id) {
        if (!index.findKey(key))
            return;
        IBST<Integer, T> group = index.retrieve();
        group.removeKey(id);
        if (group.empty())
            index.removeKey(key);
    }




	//////////////////////////////////////////////////////////
private <K extends Comparable<K>, T> LinkedList<T> listOf(IBST<K, IBST<Integer, T>> index,
                                                              K key) {
        if (index.findKey(key)) {
            return index.retrieve().inOrder();
        }
        return new LinkedList<T>();
    }
//////////////////////////////////////////////////////////
	
    public int loadRidersFromCSV(String ridersFilePath) {
        try {
            Scanner reader = new Scanner(new File(ridersFilePath));
            int count = 0;
            while (reader.hasNextLine()) { reader.nextLine(); count++; }
            reader.close();
            Rider[] records = new Rider[count];
            int used = 0;
            reader = new Scanner(new File(ridersFilePath));
            while (reader.hasNextLine()) {
                String[] fields = reader.nextLine().split(",");
                try {
                    Rider rider = new Rider(Integer.parseInt(fields[0]), fields[1], fields[2], fields[3], fields[4]);
                    records[used++] = rider;
                } catch (Exception e) { }
            }
            reader.close();
            return insertRidersMiddleFirst(records, 0, used - 1);
