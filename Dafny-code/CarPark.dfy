// Define the CarPark class
class CarPark {

  // State variables
  var totalSpaces: int  // Total number of parking spaces
  var reservedSpaces: int  // Number of reserved spaces
  var availableSpaces: int  // Available non-reserved spaces
  var availableReservedSpaces: int  // Available reserved spaces
  var parkedCars: set<int>  // Set of parked car IDs
  var subscriptions: set<int>  // Set of subscribed car IDs

  // Constructor
  constructor()
  ensures totalSpaces > 0 && availableSpaces == totalSpaces - reservedSpaces &&
            availableReservedSpaces == reservedSpaces &&
            parkedCars == {} && subscriptions == {}
  {
    totalSpaces := 100;  // Example: 100 total spaces
    reservedSpaces := 20;  // Example: 20 reserved spaces
    availableSpaces := 0;  // Temporary initialization to avoid precondition errors
    availableReservedSpaces := 0;
    parkedCars := {};
    subscriptions := {};
    new;  // Mark object as initialized

    // Now set correct values
    availableSpaces := totalSpaces - reservedSpaces;
    availableReservedSpaces := reservedSpaces;

    assert availableSpaces >= 0;  // Ensures preconditions will always hold
  }

  // Method to allow a non-subscriber car to enter the non-reserved area
  method enterCarPark(carId: int)
    modifies this
    requires carId !in parkedCars
    requires availableSpaces > 0
    ensures availableSpaces == old(availableSpaces) - 1
    ensures parkedCars == old(parkedCars) + {carId}
  {
    availableSpaces := availableSpaces - 1;
    parkedCars := parkedCars + {carId};
  }

  // Method to allow a subscriber to enter the reserved area
  method enterReservedCarPark(carId: int)
    modifies this
    requires carId in subscriptions
    requires availableReservedSpaces > 0
    ensures availableReservedSpaces == old(availableReservedSpaces) - 1
    ensures parkedCars == old(parkedCars) + {carId}
  {
    availableReservedSpaces := availableReservedSpaces - 1;
    parkedCars := parkedCars + {carId};
  }

  // Method to allow a car to leave the car park (handles both reserved and non-reserved)
  method leaveCarPark(carId: int)
    modifies this
    requires carId in parkedCars
    ensures parkedCars == old(parkedCars) - {carId}
  {
    parkedCars := parkedCars - {carId};

    if (carId in subscriptions) {
      availableReservedSpaces := availableReservedSpaces + 1;
    } else {
      availableSpaces := availableSpaces + 1;
    }
  }

  // Method to allow a car to subscribe for a reserved parking space
  method makeSubscription(carId: int)
    modifies this
    requires carId !in subscriptions
    requires |subscriptions| < reservedSpaces
    ensures subscriptions == old(subscriptions) + {carId}
  {
    subscriptions := subscriptions + {carId};
  }

  // Method to check the number of available non-reserved spaces
  method checkAvailability() returns (spaces: int)
    ensures spaces == availableSpaces
  {
    spaces := availableSpaces;
  }

  // Method to open reserved area for weekends (everyone can park in reserved spaces)
  method openReservedArea()
    modifies this
    ensures availableSpaces == totalSpaces
    ensures availableReservedSpaces == 0
  {
    availableSpaces := totalSpaces;
    availableReservedSpaces := 0;
    print "Weekend mode activated! All spaces are now open.\n";
  }

  // Method to close the car park (remove all cars)
  method closeCarPark()
    modifies this
    ensures parkedCars == {} && availableSpaces + availableReservedSpaces == totalSpaces
  {
    parkedCars := {};
    availableSpaces := totalSpaces - reservedSpaces;
    availableReservedSpaces := reservedSpaces;
    print "\nCar park closed! All cars removed.\n";
  }

  // Method to print the current status of the car park
   method printStatus()
    ensures true
  {
    print "Total spaces: ", totalSpaces, "\n";
    print "Available non-reserved: ", availableSpaces, "\n";
    print "Available reserved: ", availableReservedSpaces, "\n";
    print "Parked cars: ", parkedCars, "\n";
    print "Subscriptions: ", subscriptions, "\n";
   }

  // State invariant
  predicate valid()
    reads this
  {
    availableSpaces >= 0 && availableReservedSpaces >= 0 &&
    availableSpaces + availableReservedSpaces + |parkedCars| <= totalSpaces &&
    |subscriptions| <= reservedSpaces
  }
}

// Main program to test the CarPark class
method Main() {
  
  var carPark := new CarPark();

  // Test 1: Check initial availability
  var spaces := carPark.checkAvailability();
  print "Initial available spaces: ", spaces, "\n";

  // Test 2: Enter a non-subscriber car (only if space is available)
  if (carPark.availableSpaces > 0) {
    carPark.enterCarPark(1);
    spaces := carPark.checkAvailability();
    print "\nTest 2: Enter a non-subscriber car(car 1)  (only if space is available)\n";
    print "Available spaces after entering car 1: ", spaces, "\n";
  } else {
    print "Car park is full, cannot enter car 1.\n";
  }
  carPark.printStatus();

  // Test 3: Subscribe a car and enter reserved parking
  if (2 !in carPark.subscriptions && |carPark.subscriptions| < carPark.reservedSpaces) {
    carPark.makeSubscription(2);
    print "\nTest 3: Subscribe a car (Car 2) and enter reserved parking\n";
    print "Car 2 subscribed successfully.\n";
  } else {
    print "Subscription failed for Car 2.\n";
  }
  carPark.printStatus();

  // Test 4: Enter reserved parking (only if car 2 is subscribed)
  if (2 in carPark.subscriptions && carPark.availableReservedSpaces > 0) {
    carPark.enterReservedCarPark(2);
    print "\nTest 4: Enter reserved parking (only if car 2 is subscribed)\n";
    print "Car 2 entered reserved parking.\n";
  } else {
    if (2 !in carPark.subscriptions) {
      print "Car 2 is not subscribed, cannot enter reserved area.\n";
    } else {
      print "No reserved spaces available for Car 2.\n";
    }
  }
  carPark.printStatus();

  // Test 5: Leave reserved parking (only if the car is parked)
  if (2 in carPark.parkedCars) {
    carPark.leaveCarPark(2);
    print "\nTest 5: A car (Car 2) leave reserved parking (only if the car is parked)\n";
    print "Car 2 left reserved area.\n";
  } else {
    print "Car 2 was not parked.\n";
  }
  carPark.printStatus();

  // Test 6: Leave non-reserved parking (only if the car is parked)
  if (1 in carPark.parkedCars) {
    carPark.leaveCarPark(1);
    spaces := carPark.checkAvailability();
    print "\nTest 6: A car (Car 1) leave non-reserved parking (only if the car is parked)\n";
    print "Available spaces after car 1 left: ", spaces, "\n";
  } else {
    print "Car 1 was not parked.\n";
  }
  carPark.printStatus();

  // === Activate Weekend Mode (ALL Spaces Become Non-Reserved) ===
  print "\nActivating Weekend Mode...\n";
  carPark.openReservedArea();
  carPark.printStatus();

  // Test 7: Enter a car in weekend mode (ensure it's not already parked)
  if (3 !in carPark.parkedCars && carPark.availableSpaces > 0) {
    carPark.enterCarPark(3);
    print "\nTest 7: Enter a car (Car 3) in weekend mode\n";
    print "Car 3 entered (without subscription) in weekend mode.\n";
  } else {
    print "Car 3 is already parked OR no available spaces in weekend mode.\n";
  }
  carPark.printStatus();

  // Test 8: Leave after weekend parking
  if (3 in carPark.parkedCars) {
    carPark.leaveCarPark(3);
    print "\nTest 8: Car (Car 3) leave after weekend parking\n";
    print "Car 3 left the car park.\n";
  }
  carPark.printStatus();

  // Close car park at the end of the day
  carPark.closeCarPark();
  print "\nActivating Weekday Mode...\n";
  carPark.printStatus();
}

