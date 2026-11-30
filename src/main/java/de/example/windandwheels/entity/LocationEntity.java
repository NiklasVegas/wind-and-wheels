package de.example.windandwheels.entity;

import jakarta.persistence.*;


    @Entity
    @Table(name = "locations")
    public class LocationEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "name", nullable = false)
        private String name;
        @Column(name = "latitude", nullable = false)
        private double latitude;
        @Column(name = "longitude", nullable = false)
        private double longitude;

        public double getLongitude() {
            return longitude;
        }

        public Long getId() {
            return id;
        }

        public double getLatitude() {
            return latitude;
        }

        public String getName(){
            return name;
        }



        protected LocationEntity() {
        }
        public LocationEntity(String name, double latitude, double longitude){
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
        }

    }

