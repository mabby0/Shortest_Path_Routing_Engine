# Project 1-2: Routing Engine
BSc Computer Science project, Maastricht University

- Academic Year: 2024/2025
- Group number: 10
- Authors: Efren Gabriel Pabale, Lucian Urîtu, Lucie Helena Post, Mabby Deggiovanni, Pedro Henrique Pianna Cardoso, Tashreeq Samodien

## Description
A public transport routing engine built in Java using updated Helsinki GTFS data, with a JavaFX graphical interface, SQLite database, two routing algorithms, and Python-based transport usage analysis.
<img width="826" height="511" alt="image" src="https://github.com/user-attachments/assets/03a1e8df-f886-4bf8-a792-b554a7470358" />

## Overview
This project implements a transit route planning system capable of finding routes through Helsinki's public transport network while accounting for stops, scheduled services, and transfers between different routes.

The application combines:
* Java for the routing engine and application logic
* JavaFX for the graphical user interface
* SQLite for storing and querying GTFS data
* Python (NumPy, Pandas) for data preprocessing and transport usage analysis
<img width="1157" height="721" alt="image" src="https://github.com/user-attachments/assets/386701ac-04de-4109-91cb-623c3b63b683" />


## Routing Algorithms
Two routing approaches were implemented and evaluated.

### Dijkstra's Algorithm
A modified Dijkstra approach was used as the final routing method: 
* Guarantees an optimal route under the defined edge costs
* Accounts for public transport transfers
* Continues until the priority queue is exhausted when necessary
* More computationally expensive than A*, but still fast enough for usability purposes
  
### A* Algorithm
A* was investigated as a faster routing approach using a heuristic to guide the search toward the destination. Main characteristics: 
* Better runtime performance
* Less reliable for the requirements of the transit network
* More dependent on the chosen heuristic

The final implementation prioritizes route optimality and correctness over the lower runtime of the A* approach as it was a negligible difference.

<img width="803" height="536" alt="image" src="https://github.com/user-attachments/assets/19e5f96f-6e10-4e77-ba28-390fd340db26" />

## Data Processing
The project uses GTFS data to represent Helsinki's public transport network.
For the analysis and visualization components, the dataset was reduced to services operating on Mondays between 23 May 2025 and 15 June 2025.
Additional KML data containing transit-stop coordinates and Finnish stop names was integrated with the GTFS dataset. Since the names and coordinates between the two sources did not always correspond exactly, a spatial matching procedure was used.
Each GTFS stop was matched with the geographically closest KML stop within a 20-metre radius. The matched records were then combined into a JSON dataset containing:

- Stop ID
- Stop name
- GTFS coordinates
- Average passenger count

This preprocessing created a consistent dataset for the subsequent visualizations and transport-usage analysis.

## Transport Usage Analysis
Python was used to analyse transport usage patterns and identify periods of high demand.
Using NumPy and Pandas, GTFS-related data was processed to determine patterns such as peak usage hours.
The resulting data was used to create interactive visualizations, including heatmaps showing transport activity across the network.
<img width="699" height="524" alt="image" src="https://github.com/user-attachments/assets/a2b118bb-9189-49b8-9eb5-1f3ab017882f" />

## Database
The application uses SQLite to store and query the processed GTFS data.
Complex SQL queries were implemented to retrieve, filter, and aggregate transit records for both route planning and visualization purposes.
The database provides the underlying data layer for the Java routing engine and graphical interface.

## Prerequisites
- Java SDK installed on your device
- Maven
- VSCode
- Extension pack for java if using VSCode

## Installation and Run instructions
1. Clone repository from Gitlab into VSCode
2. Make sure to load the Java project in VSCode
3. In order to run the routing engine, set the main file as RoutingEngine.java
4. In order to run the GUI, compile it with mvn javafx:run
