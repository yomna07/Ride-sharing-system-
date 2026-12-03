

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {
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


public RideSharingSystem() {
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
        int added = 0;
        try {
            Scanner reader = new Scanner(new File(ridersFilePath));
            while (reader.hasNextLine()) {
                String[] fields = reader.nextLine().split(",");
                try {
                    Rider rider = new Rider(Integer.parseInt(fields[0]), fields[1], fields[2], fields[3], fields[4]);
                    if (addRider(rider)) {
                        added++;
                    }
                } catch (Exception e) {
                }
            }
            reader.close();
            return added;
        } catch (FileNotFoundException e) {
            return -1;
        }
    }
//////////////////////////////////////////////////////////
    public int loadDriversFromCSV(String driversFilePath) {
        int added = 0;
        try {
            Scanner reader = new Scanner(new File(driversFilePath));
            while (reader.hasNextLine()) {
                String[] fields = reader.nextLine().split(",");
                try {
                    VehicleType type = VehicleType.valueOf(fields[4]);
                    Driver driver = new Driver(Integer.parseInt(fields[0]), fields[1], fields[2], fields[3], type);
                    if (addDriver(driver)) {
                        added++;
                    }
                } catch (Exception e) {
                }
            }
            reader.close();
            return added;
        } catch (FileNotFoundException e) {
            return -1;
        }
    }
//////////////////////////////////////////////////////////
    public int loadRidesFromCSV(String ridesFilePath) {
        int added = 0;
        try {
            Scanner reader = new Scanner(new File(ridesFilePath));
            while (reader.hasNextLine()) {
                String[] fields = reader.nextLine().split(",");
                try {
                    ITimeSlot slot = new TimeSlot(DateTime.parse(fields[2]), DateTime.parse(fields[3]));
                    int driverId = Integer.parseInt(fields[5]);
                    int rideId = -1;
                    if (fields[0].equals("PRIVATE")) {
                        int riderId = Integer.parseInt(fields[6]);
                        rideId = schedulePrivateRide(fields[1], fields[4], slot, riderId, driverId);
                    } else if (fields[0].equals("SHARED")) {
                        String[] idParts = fields[6].split(";");
                        int[] riderIds = new int[idParts.length];
                        for (int i = 0; i < idParts.length; i++)
                            riderIds[i] = Integer.parseInt(idParts[i]);
                        rideId = scheduleSharedRide(fields[1], fields[4], slot, riderIds, driverId);
                    }
                    if (rideId != -1)
                        added++;
                } catch (Exception e) {
                }
            }
            reader.close();
            return added;
        } catch (FileNotFoundException e) {
            return -1;
        }
    }
//////////////////////////////////////////////////////////
    public boolean addRider(IRider rider) {
        if (rider == null)
            return false;
        if (ridersById.findKey(rider.getId()))
            return false;
        ridersById.insert(rider.getId(), rider);
        addToIndex(ridersByName, rider.getName(), rider.getId(), rider);
        addToIndex(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }
//////////////////////////////////////////////////////////
    public IRider searchRiderById(int riderId) {
        if (!ridersById.findKey(riderId)) {
            return null;
        }
        return ridersById.retrieve();
    }

//////////////////////////////////////////////////////////
public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return listOf(ridersByHomeCity, homeCity);
    }

/////////////////////////////////////////////////
public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }
//////////////////////////////////////////////////////////
public LinkedList<IRider> searchRidersByName(String fullName) {
        return listOf(ridersByName, fullName);
    }

/////////////////////////////////////////////////////////////
 public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);
        if (rider == null)
            return false;
        LinkedList<IRide> scheduledRides = rider.getSchedule().inOrder();
        if (!scheduledRides.empty()) {
            scheduledRides.findFirst();
            while (!scheduledRides.last()) {
                leaveRide(rider, scheduledRides.retrieve());
                scheduledRides.findNext();
            }
            leaveRide(rider, scheduledRides.retrieve());
        }
        ridersById.removeKey(riderId);
        removeFromIndex(ridersByName, rider.getName(), riderId);
        removeFromIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
        return true;
    }


/////////////////////////////////////////////////////////////
	
    private void leaveRide(IRider rider, IRide ride) {
        if (ride instanceof ISharedRide) {
            ISharedRide sharedRide = (ISharedRide) ride;
            sharedRide.removeParticipantById(rider.getId());
            rider.getSchedule().removeKey(ride.getTimeSlot());
            if (sharedRide.isEmpty())
                deleteRide(ride);
        } else {
            deleteRide(ride);
        }
    }

	/////////////////////////////////////////////////////
public IDriver searchDriverById(int driverId) {
        if (!driversById.findKey(driverId)) {
            return null;
        }

        return driversById.retrieve();
    }

	//////////////////////////////////////////////////////////
public boolean addDriver(IDriver driver) {
        if (driver == null)
            return false;
        if (driversById.findKey(driver.getId()))
            return false;
        if (driversByPlate.findKey(driver.getVehiclePlate()))
            return false;
        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        addToIndex(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }


	//////////////////////////////////////////////////////////
public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);
        if (driver == null)
            return false;
        LinkedList<IRide> scheduledRides = driver.getSchedule().inOrder();
        if (!scheduledRides.empty()) {
            scheduledRides.findFirst();
            while (!scheduledRides.last()) {
                deleteRide(scheduledRides.retrieve());
                scheduledRides.findNext();
            }
            deleteRide(scheduledRides.retrieve());
        }
        driversById.removeKey(driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromIndex(driversByVehicleType, driver.getVehicleType(), driverId);
        return true;
    }

	//////////////////////////////////////////////////////////
public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

//////////////////////////////////////////////////////////
	 public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return listOf(driversByVehicleType, vehicleType);
    }

	//////////////////////////////////////////////////////////////////////////////////////////////////////////////////


		public LinkedList<IRide> getAllRidesAlphabetically() {
		return joinRides(ridesByPickupLocation.inOrder());
    	}

    
	///////////////////////////////////////////
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        return listOf(ridesByPickupLocation , pickupLocation);
    }
    
   ////////////////////////////////////////// 
    
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
		
		return joinRides(ridesByPickupTime.rangeSearch(from, to));
		
	}
    
    ///////////////////////////////////////////
    
    
    public LinkedList<IRide> searchRidesByRiderName (String riderName) {
    	
    	LinkedList<IRider> riders = listOf (ridersByName , riderName );
    	IBST<Integer , IRide > found = new BST<Integer , IRide>();
    	
    	if (!riders.empty()){
    		
    		riders.findFirst();
    		while ( ! riders.last()) {
    			addRides(found , riders.retrieve());
    			riders.findNext();
    		}
    		addRides(found , riders.retrieve());
    	}
    	return found.inOrder();
    	   
    }
    
    ////////////////////////////////////
    
  
    public void addRideToIndexes( IRide ride) {
    	ridesById.insert(ride.getRideId(), ride);
    	
    	addToIndex( ridesByPickupLocation , ride.getPickupLocation() , ride.getRideId() , ride);
    	addToIndex (ridesByPickupTime , ride.getTimeSlot().getStart() , ride.getRideId() , ride);
    	
    	}
    
   
 

  ////////////////////////////////////////////
    
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot , VehicleType vehicleType){
    	LinkedList<IDriver> available = new LinkedList<IDriver>();
    	LinkedList<IDriver> allDrivers = listOf (driversByVehicleType , vehicleType); 
    	
    	if (allDrivers.empty())
    		return available;
    	
    	allDrivers.findFirst();
    	while ( !allDrivers.last() ) {
    		if ( !allDrivers.retrieve().getSchedule().findKey(timeSlot) )
    			available.insert(allDrivers.retrieve());
    		allDrivers.findNext();
    		
    	}
    	
    	if ( !allDrivers.retrieve().getSchedule().findKey(timeSlot) )
			available.insert(allDrivers.retrieve());
    	
    	
    	return available;
    	
    }
    
    
///////////////////////////////////////////
	
	

	public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId) {
		
		if (timeSlot == null)
			return -1;
		
		IRider rider = searchRiderById(riderId);
		IDriver driver = searchDriverById(driverId);
		
		if ( rider == null || driver == null )
			return -1;
		
		if (rider.getSchedule().findKey(timeSlot))
			return -1;
		if (driver.getSchedule().findKey(timeSlot))
			return -1;
	
		
		IRide pRide = new PrivateRide  ( nextRideId++ , pickupLocation , dropoffLocation , timeSlot  , driver , rider);
		rider.getSchedule().insert(timeSlot, pRide);
		driver.getSchedule().insert(timeSlot , pRide);
		addRideToIndexes(pRide);
		return pRide.getRideId();
	}

	////////////////////////////////

	public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId) {
		
		if (timeSlot == null || riderIds == null)
			return -1;
		
		if (riderIds.length < 2)
			return -1;
		
		IDriver driver = searchDriverById(driverId);
		if (driver == null || driver.getSchedule().findKey(timeSlot))
			return -1;
		
		SharedRide sRide = new SharedRide ( nextRideId , pickupLocation , dropoffLocation , timeSlot , driver );

		IRider riders[] = new IRider[ riderIds.length ];
		
		for ( int i = 0 ; i < riderIds.length ; i++) {
			IRider rider = searchRiderById (riderIds[i]);
			riders[i] = rider;
			if (riders[i] == null || riders[i].getSchedule().findKey(timeSlot))
				return -1;
			if ( !sRide.addParticipant(riders[i]))
				return -1;
		}
		nextRideId++;
		
		for (int i = 0 ; i < riders.length ; i++ ) 
			riders[i].getSchedule().insert(timeSlot, sRide);
		driver.getSchedule().insert(timeSlot, sRide);
		addRideToIndexes(sRide);
		return sRide.getRideId();
		
		
	}
	
	//////////////////////////////////////////
	
	

	public boolean cancelRide(int rideId) {
		
		if (!ridesById.findKey(rideId))
			return false;
		
		deleteRide(ridesById.retrieve());
			return true;
	}
	
	/////////////////////////////////////
	
	private void deleteRide(IRide ride) {
		ITimeSlot time = ride.getTimeSlot();
		ridesById.removeKey(ride.getRideId());
		removeFromIndex (ridesByPickupLocation , ride.getPickupLocation() , ride.getRideId());
		removeFromIndex (ridesByPickupTime , time.getStart() , ride.getRideId() );
		
		ride.getDriver().getSchedule().removeKey(time);
		
		if (ride instanceof PrivateRide) {
			IPrivateRide pRide = (IPrivateRide) ride;
			pRide.getRider().getSchedule().removeKey(time);
			
		}
		
		else {
			LinkedList<IRider> riders = ((ISharedRide) ride).getParticipants();
			if (riders.empty())
				return;
			
			riders.findFirst();
			while (!riders.last()) {
				riders.retrieve().getSchedule().removeKey(time);
				riders.findNext();
			}
			
			riders.retrieve().getSchedule().removeKey(time);
		}
		
		
		
	}

	
	//////////////////////////////////////////////
	
	public LinkedList<IRider> getSharedRideParticipants(int rideId) {
		
		if (!ridesById.findKey(rideId))
			return new LinkedList<IRider>();
		
		IRide ride = ridesById.retrieve();
		if (!( ride instanceof SharedRide))
			return new LinkedList<IRider>();
		
		return ((ISharedRide) ride).getParticipants();

	}


	////////////////////////////////////////
	
	public int nbKeyCompRiderById(int riderId) {
		return ridersById.nbKeyComp(riderId);
	
	}
	
	/////////////////////////////////////


	public int indexSize (IndexName index) {
		
		switch(index) {
		
		case RIDERS_BY_ID:
			return ridersById.size();
		case RIDERS_BY_NAME:
			return ridersByName.size();
		case RIDERS_BY_HOME_CITY:
			return ridersByHomeCity.size();
		case DRIVERS_BY_ID:
			return driversById.size();
		case DRIVERS_BY_PLATE:
			return driversByPlate.size();
		case DRIVERS_BY_VEHICLE_TYPE:
			return driversByVehicleType.size();
		case RIDES_BY_ID:
			return ridesById.size();
		case RIDES_BY_PICKUP_LOCATION:
			return ridesByPickupLocation.size();
		case RIDES_BY_PICKUP_TIME:
			return ridesByPickupTime.size();
			}
		return -1;

		}
		
	//////////////////////////////////////

	public int indexHeight(IndexName index) {
		
		switch (index) {
		
		case RIDERS_BY_ID:
			return ridersById.height();
		case RIDERS_BY_NAME:
			return ridersByName.height();
		case RIDERS_BY_HOME_CITY:
			return ridersByHomeCity.height();
		case DRIVERS_BY_ID:
			return driversById.height();
		case DRIVERS_BY_PLATE:
			return driversByPlate.height();
		case DRIVERS_BY_VEHICLE_TYPE:
			return driversByVehicleType.height();
		case RIDES_BY_ID:
			return ridesById.height();
		case RIDES_BY_PICKUP_LOCATION:
			return ridesByPickupLocation.height();
		case RIDES_BY_PICKUP_TIME:
			return ridesByPickupTime.height();
			}
		return -1;
		
	}
	
	////////////////////////////////////////////
	
	
	private LinkedList<IRide> joinRides(LinkedList <IBST <Integer , IRide >> innerRides){ // add rides of inner trees to a list
		
		LinkedList <IRide> list= new LinkedList<IRide>();
		
		if (innerRides.empty())
			return list;
		
		innerRides.findFirst();
		while (!innerRides.last()) {
			addAll(list , innerRides.retrieve().inOrder());
			innerRides.findNext();
		
		}
		addAll(list , innerRides.retrieve().inOrder());
		return list;
	}
	
	/////////////////////////////////////////
	
	
	private void addRides(IBST<Integer , IRide> found , IPerson person) {
		LinkedList<IRide> rides = person.getSchedule().inOrder();
		
		if (rides.empty())
			return;
		
		rides.findFirst();
		while (!rides.last()) {
			found.insert(rides.retrieve().getRideId() , rides.retrieve());
			rides.findNext();
		}
		
		found.insert(rides.retrieve().getRideId(), rides.retrieve());
	}
	
	
	///////////////////////////////////////////////////
	private void addAll(LinkedList<IRide> to , LinkedList<IRide> from) { //helper method to add rides from list "from" to list "to"
		
		if (from.empty())
			return;
		
		from.findFirst();
		while (!from.last()) {
			to.insert(from.retrieve());
			from.findNext();
		}
		
		to.insert(from.retrieve());
	}
	
 
