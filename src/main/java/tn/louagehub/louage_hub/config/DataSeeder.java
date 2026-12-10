package tn.louagehub.louage_hub.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.louagehub.louage_hub.model.Departure;
import tn.louagehub.louage_hub.model.DepartureStatus;
import tn.louagehub.louage_hub.model.Driver;
import tn.louagehub.louage_hub.model.Reservation;
import tn.louagehub.louage_hub.model.ReservationStatus;
import tn.louagehub.louage_hub.model.Route;
import tn.louagehub.louage_hub.model.Station;
import tn.louagehub.louage_hub.model.Vehicle;
import tn.louagehub.louage_hub.repository.DepartureRepository;
import tn.louagehub.louage_hub.repository.DriverRepository;
import tn.louagehub.louage_hub.repository.ReservationRepository;
import tn.louagehub.louage_hub.repository.RouteRepository;
import tn.louagehub.louage_hub.repository.StationRepository;
import tn.louagehub.louage_hub.repository.VehicleRepository;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final StationRepository stationRepository;
	private final RouteRepository routeRepository;
	private final DriverRepository driverRepository;
	private final VehicleRepository vehicleRepository;
	private final DepartureRepository departureRepository;
	private final ReservationRepository reservationRepository;

	@Override
	@Transactional
	public void run(String... args) {
		if (stationRepository.count() > 0) {
			return;
		}

		Station tunis = station("Bab Alioua", "Tunis");
		Station sousse = station("Sousse station", "Sousse");
		Station sfax = station("Sfax station", "Sfax");
		Station monastir = station("Monastir station", "Monastir");
		Station nabeul = station("Nabeul station", "Nabeul");
		Station gabes = station("Gabès station", "Gabès");

		Route tunisToSousse = route(tunis, sousse, "14.000");
		route(tunis, sfax, "23.500");
		route(tunis, nabeul, "7.500");
		route(sousse, monastir, "3.000");
		route(sousse, sfax, "13.000");
		route(sousse, tunis, "14.000");
		route(sfax, gabes, "11.000");
		route(monastir, sousse, "3.000");

		Driver mohamed = driver("Mohamed Ben Ali", "55123456", "TN-2019-1042");
		Driver salma = driver("Salma Trabelsi", "22987654", "TN-2021-3381");
		Driver youssef = driver("Youssef Gharbi", "98441220", "TN-2018-7720");
		Driver amira = driver("Amira Mansour", "52310778", "TN-2022-1594");

		Vehicle mohamedVan = vehicle("184 TN 2345", 8, mohamed);
		Vehicle salmaVan = vehicle("217 TN 1180", 8, salma);
		vehicle("96 TN 4521", 8, youssef);
		vehicle("305 TN 7788", 8, amira);

		Departure first = departure(tunisToSousse, mohamedVan, LocalDateTime.now().minusMinutes(40));
		departure(tunisToSousse, salmaVan, LocalDateTime.now().minusMinutes(12));

		reservation(first, "Amina Khaled", "22111001");
		reservation(first, "Hichem Jaziri", "55443322");
	}

	private Station station(String name, String city) {
		Station station = new Station();
		station.setName(name);
		station.setCity(city);
		return stationRepository.save(station);
	}

	private Route route(Station origin, Station destination, String price) {
		Route route = new Route();
		route.setOrigin(origin);
		route.setDestination(destination);
		route.setPrice(new BigDecimal(price));
		return routeRepository.save(route);
	}

	private Driver driver(String fullName, String phone, String licenseNumber) {
		Driver driver = new Driver();
		driver.setFullName(fullName);
		driver.setPhone(phone);
		driver.setLicenseNumber(licenseNumber);
		return driverRepository.save(driver);
	}

	private Vehicle vehicle(String plateNumber, int seatCapacity, Driver driver) {
		Vehicle vehicle = new Vehicle();
		vehicle.setPlateNumber(plateNumber);
		vehicle.setSeatCapacity(seatCapacity);
		vehicle.setDriver(driver);
		return vehicleRepository.save(vehicle);
	}

	private Departure departure(Route route, Vehicle vehicle, LocalDateTime joinedAt) {
		Departure departure = new Departure();
		departure.setRoute(route);
		departure.setVehicle(vehicle);
		departure.setStatus(DepartureStatus.QUEUED);
		departure.setJoinedAt(joinedAt);
		return departureRepository.save(departure);
	}

	private void reservation(Departure departure, String passengerName, String phone) {
		Reservation reservation = new Reservation();
		reservation.setDeparture(departure);
		reservation.setPassengerName(passengerName);
		reservation.setPhone(phone);
		reservation.setStatus(ReservationStatus.CONFIRMED);
		reservationRepository.save(reservation);
	}
}
