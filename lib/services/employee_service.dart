import 'api_client.dart';

class EmployeeService {
  final ApiClient _api;
  EmployeeService({ApiClient? apiClient}) : _api = apiClient ?? ApiClient();

  Future<List<Map<String, dynamic>>> listEmployees() async {
    final data = await _api.get('/api/employees') as List;
    return data.map((e) => (e as Map).cast<String, dynamic>()).toList();
  }

  Future<Map<String, dynamic>> getEmployee(int id) async {
    final data = await _api.get('/api/employees/$id') as Map;
    return data.cast<String, dynamic>();
  }

  Future<Map<String, dynamic>> createEmployee({
    required String employeeCode,
    required String firstName,
    required String lastName,
    required String email,
    required String password,
    String role = 'EMPLOYEE',
    bool active = true,
  }) async {
    final data = await _api.post('/api/employees', body: {
      'employeeCode': employeeCode,
      'firstName': firstName,
      'lastName': lastName,
      'email': email,
      'password': password,
      'role': role,
      'active': active,
    }) as Map;
    return data.cast<String, dynamic>();
  }

  Future<Map<String, dynamic>> updateEmployee(int id, Map<String, dynamic> patch) async {
    final data = await _api.put('/api/employees/$id', body: patch) as Map;
    return data.cast<String, dynamic>();
  }

  Future<void> deleteEmployee(int id) async {
    await _api.delete('/api/employees/$id');
  }

  Future<List<Map<String, dynamic>>> attendanceHistory(int id) async {
    final data = await _api.get('/api/employees/$id/attendance') as List;
    return data.map((e) => (e as Map).cast<String, dynamic>()).toList();
  }
}

