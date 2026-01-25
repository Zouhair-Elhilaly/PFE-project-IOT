import 'package:flutter/material.dart';
import 'login_page.dart';
import 'dashboard_page.dart';
import 'attendance_page.dart';
import 'reports_page.dart';

void main() {
  runApp(const AttendanceApp());
}

class AttendanceApp extends StatelessWidget {
  const AttendanceApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Gestion de Pointage',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
        useMaterial3: true,
      ),
      initialRoute: '/',
      routes: {
        '/': (context) => const LoginPage(),
        '/dashboard': (context) => const DashboardPage(),
        '/attendance': (context) => const AttendancePage(),
        '/reports': (context) => const ReportsPage(),
      },
    );
  }
}
