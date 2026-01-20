package com.example.androidProjee.dto;

public class RegisterRequest {


        private int id;

        private String username;
        private String password;
        private String name;
        private String lastname;
        private String email;
        private int kurumId;
        private String role;

        public int getKurumId() {
            return kurumId;
        }

        public void setKurumId(int kurumId) {
            this.kurumId = kurumId;
        }

        public String getRole() {
        return role;
        }

        public void setRole(String role) {
        role = role;
    }

        public String getLastname() {
            return lastname;
        }

        public void setLastname(String lastname) {
            this.lastname = lastname;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }




        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }


        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }


        public void setUsername(String username) {
            this.username = username;
        }


        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

    }

