import 'package:flutter/material.dart';

class AttendancePage extends StatelessWidget {
  const AttendancePage({super.key});

  @override
  Widget build(BuildContext context) {
    // Simulated data
    final List<Map<String, String>> attendanceList = [
      {'name': 'Ahmed Ben Ali', 'time': '08:00', 'status': 'Présent', 'device': 'IoT-01'},
      {'name': 'Sonia Mansour', 'time': '08:15', 'status': 'Présent', 'device': 'IoT-02'},
      {'name': 'Karim Dridi', 'time': '09:05', 'status': 'Retard', 'device': 'IoT-01'},
      {'name': 'Meriem Saidi', 'time': '-', 'status': 'Absent', 'device': '-'},
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('Gestion de Pointage'),
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16.0),
            child: TextField(
              decoration: InputDecoration(
                hintText: 'Rechercher un employé...',
                prefixIcon: const Icon(Icons.search),
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(10)),
              ),
            ),
          ),
          Expanded(
            child: ListView.builder(
              itemCount: attendanceList.length,
              itemBuilder: (context, index) {
                final item = attendanceList[index];
                return ListTile(
                  leading: CircleAvatar(
                    backgroundColor: _getStatusColor(item['status']!),
                    child: const Icon(Icons.person, color: Colors.white),
                  ),
                  title: Text(item['name']!),
                  subtitle: Text('Heure: ${item['time']} | Appareil: ${item['device']}'),
                  trailing: Chip(
                    label: Text(
                      item['status']!,
                      style: const TextStyle(color: Colors.white, fontSize: 12),
                    ),
                    backgroundColor: _getStatusColor(item['status']!),
                  ),
                );
              },
            ),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          // Manual refresh or entry
        },
        child: const Icon(Icons.refresh),
      ),
    );
  }

  Color _getStatusColor(String status) {
    switch (status) {
      case 'Présent':
        return Colors.green;
      case 'Retard':
        return Colors.orange;
      case 'Absent':
        return Colors.red;
      default:
        return Colors.grey;
    }
  }
}
