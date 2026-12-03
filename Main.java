

import java.util.Scanner;

public class Main {

	static Scanner input = new Scanner(System.in);

	public static void main(String args[]) {

		RideSharingSystem rideSharing = new RideSharingSystem();

		// reading files

		int file1 = rideSharing.loadRidersFromCSV("riders_100.csv");
		if (file1 == -1)
			System.out.println("couldnt open riders_100.csv");
		else
			System.out.println("loaded " + file1 + " riders ");

		int file2 = rideSharing.loadDriversFromCSV("drivers_30.csv");
		if (file2 == -1)
			System.out.println("couldnt open drivers_30.csv");
		else
			System.out.println("loaded " + file2 + " drivers ");

		int file3 = rideSharing.loadRidesFromCSV("rides_40.csv");
		if (file3 == -1)
			System.out.println("couldnt open rides_40.csv");
		else
			System.out.println("loaded " + file3 + " rides ");

		while (true) {
			System.out.println("* * * * Main Menu * * * *");

			System.out.println("1) List all riders.");
			System.out.println("2) Search for a rider by ID.");
			System.out.println("3) Search for all riders by home city.");
			System.out.println("4) List all rides alphabetically by pick up location");
			System.out.println("5) Show rider or driver schedule");
			System.out.println("6) size, height, smallest possible height of all indexes");
			System.out.println("7) Add a rider.");
			System.out.println("8) list rides in time range.");
			System.out.println("9)find available drivers.");
			System.out.println("10) Add a ride.");
			System.out.println("11) cancel a ride.");
			System.out.println("12) remove rider.");
			System.out.println("0) Exit the program.");

			System.out.println("Enter choice");
			int choice = input.nextInt();
			input.nextLine();

			switch (choice) {

			case 0:
				System.out.println("Exiting program.");
				return;

			case 1: // print all riders
				printList(rideSharing.getAllRiders());
				break;

			case 2: // search rider by id
				System.out.println("enter rider ID.");
				int id = input.nextInt();
				IRider IDsearch = rideSharing.searchRiderById(id);
				if (IDsearch == null)
					System.out.println("no rider found");
				else
					System.out.println(IDsearch.toString());
				System.out.println("\n key comparisons: " + rideSharing.nbKeyCompRiderById(id));

				break;

			case 3: // search riders by home city
				System.out.println("Enter rider home city to search");
				String city = input.nextLine();
				printList(rideSharing.searchRidersByHomeCity(city));
				break;

			case 4: // list alphabetically by pickup location
				printList(rideSharing.getAllRidesAlphabetically());
				break;

			case 5: // show schedule
				System.out.println("1) Rider 2) driver");
				int type = input.nextInt();
				System.out.println("Enter ID");
				int ID = input.nextInt();
				
				if (type == 1) {
					if (! (rideSharing.searchRiderById(ID) == null ))
						printList(rideSharing.searchRiderById(ID).getSchedule().inOrder());
					else
						System.out.println ("Rider ID doesnt exist");
					}
				
				if (type == 2) {
					if (! (rideSharing.searchDriverById(ID) == null ))
						printList(rideSharing.searchDriverById(ID).getSchedule().inOrder());
					else
						System.out.println ("Driver ID doesnt exist");}
				break;

			case 6: // size height smallest possible height

				IndexName indexes[] = IndexName.values();
				for (int i = 0; i < indexes.length; i++) {
					int size = rideSharing.indexSize(indexes[i]);
					int height = rideSharing.indexHeight(indexes[i]);
					System.out.println("index: " + indexes[i] + " size: " + size + " height: " + height
							+ " smallest possible height: " + smallestHeight(size));

				}
				break;

			case 7: // add a rider
				System.out.println("Enter rider name: ");
				String riderName = input.nextLine();

				System.out.println("Enter rider ID: ");
				int riderID = input.nextInt();
				input.nextLine();

				System.out.println("Enter rider phone number: ");
				String riderPhone = input.nextLine();

				System.out.println("Enter rider email: ");
				String riderEmail = input.nextLine();

				System.out.println("Enter rider home city: ");
				String riderCity = input.nextLine();

				try {
					Rider rider = new Rider(riderID, riderName, riderEmail, riderPhone, riderCity);
					if (rideSharing.addRider(rider))
						System.out.println("Rider added successfully");
					else
						System.out.println("Rider not added");

				} catch (IllegalArgumentException e) {
					System.out.println(e.getMessage());

				}

				break;

			case 8: // list rides in range
				System.out.println("Enter start time: MM/DD/YYYY HH:MM");
				DateTime from = DateTime.parse(input.nextLine());

				System.out.println("enter end time: MM/DD/YYYY HH:MM");
				DateTime to = DateTime.parse(input.nextLine());

				printList(rideSharing.searchRidesByPickupTimeRange(from, to));
				break;

			case 9: // available drivers
				System.out.println("Enter driver vehicle type: SEDAN, LUXURY_SEDAN, SUV, VAN) ");
				VehicleType vType = VehicleType.valueOf(input.nextLine());

				System.out.println("Enter start time MM/DD/YYYY HH:MM");
				DateTime searchFrom = DateTime.parse(input.nextLine());

				System.out.println("Enter end time MM/DD/YYYY HH:MM");
				DateTime searchTo = DateTime.parse(input.nextLine());

				TimeSlot time = new TimeSlot(searchFrom, searchTo);

				printList(rideSharing.findAvailableDrivers(time, vType));
				break;

			case 10: // add ride

				System.out.println("Enter pickup location: ");
				String pickupL = input.nextLine();

				System.out.println("Enter dropoff location: ");
				String dropoffL = input.nextLine();

				System.out.println("Enter pickup date and time: MM/DD/YYYY HH:MM"); // pick up date/time
				DateTime start = DateTime.parse(input.nextLine());

				System.out.println("Enter dropoff date and time: MM/DD/YYYY HH:MM"); // drop off date/time
				DateTime end = DateTime.parse(input.nextLine());

				TimeSlot rideTime = null;

				try {
					rideTime = new TimeSlot(start, end);

				} catch (IllegalArgumentException e) {
					System.out.println(e.getMessage());
					break;

				}

				System.out.println("Enter pickup driver ID: ");
				int rideDriverID = input.nextInt();

				System.out.println("a) Private ride , b) Shared ride:");
				char rideType = input.next().charAt(0);

				if (rideType == 'a') {

					System.out.println("Enter rider id:");
					int rideRiderID = input.nextInt();

					int addID = rideSharing.schedulePrivateRide(pickupL, dropoffL, rideTime, rideRiderID, rideDriverID);
					if (addID == -1)
						System.out.println("Private Ride not scheduled");

					else
						System.out.println("Private ride is scheduled successfully!\nRide ID: " + addID);

				}

				if (rideType == 'b') {

					System.out.println("How many riders? (at least 2): ");
					int count = input.nextInt();

					if (count < 2) {
						System.out.println("Shared ride needs more than one rider.");
						break;
					}

					int[] riderIds = new int[count];
					for (int i = 0; i < count; i++) {
						System.out.println("Enter rider ID: ");
						riderIds[i] = input.nextInt();

					}
					int addID = rideSharing.scheduleSharedRide(pickupL, dropoffL, rideTime, riderIds, rideDriverID);

					if (addID == -1)
						System.out.println("Shared ride not scheduled ");
					else
						System.out.println("Shared ride scheduled successfully!\nRide Id: " + addID);

				}

				break;

			case 11: // cancel ride
				System.out.println("Enter ride ID you want to cancel");
				int cancelID = input.nextInt();
				if (rideSharing.cancelRide(cancelID))
					System.out.println("Ride cancelled successfully!");
				else
					System.out.println("Ride not cancelled");
				break;

			case 12: // remove rider
				System.out.println("Enter rider ID you want to remove");
				int remove = input.nextInt();

				if (rideSharing.removeRider(remove))
					System.out.println("Rider removed successfully!");
				else
					System.out.println("Rider not removed");

				break;

			}
		}
	}

	public static <T> void printList(LinkedList<T> L) {

		if (L == null || L.empty()) {
			System.out.println("No records found.");
			return;
		}
		L.findFirst();
		while (!L.last()) {
			System.out.println(L.retrieve());
			L.findNext();
		}
		System.out.println(L.retrieve());

	}

	private static int smallestHeight(int size) {

		int height = 0;
		int full = 0;
		while (full < size) {
			height++;
			full = 2 * full + 1;
		}
		return height;
	}

}
