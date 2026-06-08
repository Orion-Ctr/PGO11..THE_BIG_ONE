# MediaLab Reservation System

An application for managing equipment reservations at a university media lab.

## Classes

- Main - starts the program and handles the menu
- Student - represents a student borrowing equipment
- Equipment - abstract base class for all equipment types
- LaptopSet - concrete equipment type: laptop set
- CameraKit - concrete equipment type: camera kit
- Reservation - connects a student, equipment, days, and status
- ReservationService - all business logic for creating and returning reservations
- LoyaltyDiscountPolicy - applies a 10% discount for students with 100+ loyalty points
- ReservationException - custom exception for reservation errors

## Interfaces

- Displayable - implemented by Equipment and Reservation, returns readable console text
- DiscountPolicy - implemented by LoyaltyDiscountPolicy, calculates reservation discounts
- Reportable - implemented by ReservationService, prints the completed reservations report

## Enum

- ReservationStatus - ACTIVE, RETURNED, CANCELLED
