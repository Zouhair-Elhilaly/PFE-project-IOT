import 'api_client.dart';

class AttendanceService {
  final ApiClient _api;
  AttendanceService({ApiClient? apiClient}) : _api = apiClient ?? ApiClient();

  Future<List<Map<String, dynamic>>> listAttendance({int? employeeId}) async {
    final data = await _api.get(
      '/api/attendance',
      query: employeeId == null ? null : {'employeeId': employeeId},
    ) as List;
    return data.map((e) => (e as Map).cast<String, dynamic>()).toList();
  }

  Future<Map<String, dynamic>> logEvent({
    required String employeeCode,
    required String type, // CHECK_IN / CHECK_OUT
    String? siteId,
    String? siteName,
    String? deviceId,
    DateTime? eventTime,
  }) async {
    final data = await _api.post('/api/attendance/log', auth: false, body: {
      'employeeCode': employeeCode,
      'type': type,
      'eventTime': eventTime?.toIso8601String(),
      'siteId': siteId,
      'siteName': siteName,
      'deviceId': deviceId,
    }) as Map;
    return data.cast<String, dynamic>();
  }
}

