import 'package:flutter/material.dart';

class ReportsPage extends StatelessWidget {
  const ReportsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Rapports de Pointage'),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          _buildReportItem('Rapport Hebdomadaire', '01 Oct - 07 Oct', Icons.calendar_view_week),
          _buildReportItem('Rapport Mensuel', 'Septembre 2023', Icons.calendar_month),
          _buildReportItem('Rapport d\'Absences', 'Cumul Annuel', Icons.person_off),
          _buildReportItem('Statistiques IoT', 'Performance Capteurs', Icons.settings_input_component),
        ],
      ),
    );
  }

  Widget _buildReportItem(String title, String subtitle, IconData icon) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: Icon(icon, color: Colors.deepPurple),
        title: Text(title),
        subtitle: Text(subtitle),
        trailing: const Icon(Icons.download),
        onTap: () {
          // Trigger report download or view
        },
      ),
    );
  }
}
