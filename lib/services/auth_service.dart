import 'api_client.dart';
import 'token_storage.dart';

class AuthService {
  final ApiClient _api;
  final TokenStorage _tokenStorage;

  AuthService({ApiClient? apiClient, TokenStorage? tokenStorage})
      : _tokenStorage = tokenStorage ?? TokenStorage(),
        _api = apiClient ?? ApiClient(tokenStorage: tokenStorage);

  Future<Map<String, dynamic>> login({required String email, required String password}) async {
    final data = await _api.post(
      '/api/auth/login',
      auth: false,
      body: {'email': email, 'password': password},
    );
    final token = (data['token'] as String?) ?? '';
    if (token.isEmpty) throw ApiException(500, 'Missing token in response');
    await _tokenStorage.saveToken(token);
    return (data['employee'] as Map).cast<String, dynamic>();
  }

  Future<void> logout() => _tokenStorage.clear();
}

