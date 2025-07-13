import React, { useState } from 'react';
import { View, StyleSheet, Button, Text, ScrollView, Alert, SafeAreaView, StatusBar } from 'react-native';
import { WebView } from 'react-native-webview';

const DebugKakaoMap = () => {
  const [logs, setLogs] = useState([]);
  const [showMap, setShowMap] = useState(false);
  
  // 실제 API 키로 교체하세요
  const KAKAO_API_KEY = '36210fdb2fef5b829de5077859a3d333';

  const addLog = (message) => {
    const timestamp = new Date().toLocaleTimeString();
    setLogs(prev => [...prev, `[${timestamp}] ${message}`]);
    console.log(`[DEBUG] ${message}`);
  };

  const clearLogs = () => {
    setLogs([]);
  };

  // 더 자세한 디버깅 HTML
  const debugHtml = `
    <!DOCTYPE html>
    <html>
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>디버그 지도</title>
        <style>
            body, html { 
                margin: 0; 
                padding: 0; 
                width: 100%; 
                height: 100%; 
                font-family: Arial, sans-serif;
            }
            #status {
                position: fixed;
                top: 0;
                left: 0;
                right: 0;
                background: rgba(0,0,0,0.8);
                color: white;
                padding: 10px;
                font-size: 14px;
                z-index: 1000;
                max-height: 150px;
                overflow-y: auto;
            }
            #map { 
                width: 100%; 
                height: 100vh; 
                background-color: #f0f0f0;
                margin-top: 150px;
            }
        </style>
    </head>
    <body>
        <div id="status">초기화 중...</div>
        <div id="map"></div>
        
        <script>
            // 로그 함수
            function sendLog(message) {
                console.log(message);
                document.getElementById('status').innerHTML += '<br>' + message;
                
                if (window.ReactNativeWebView) {
                    window.ReactNativeWebView.postMessage(JSON.stringify({
                        type: 'log',
                        message: message
                    }));
                }
            }

            // 1단계: 기본 JavaScript 확인
            sendLog('1. JavaScript 실행 시작');
            
            // 2단계: 네트워크 연결 확인
            fetch('https://www.google.com/', { mode: 'no-cors' })
                .then(() => sendLog('2. 네트워크 연결 OK'))
                .catch(err => sendLog('2. 네트워크 연결 실패: ' + err.message));

            // 3단계: 카카오 API 스크립트 동적 로드
            sendLog('3. 카카오 API 스크립트 로드 시작');
            
            const script = document.createElement('script');
            script.type = 'text/javascript';
            script.src = 'https://dapi.kakao.com/v2/maps/sdk.js?appkey=${KAKAO_API_KEY}';
            
            script.onload = function() {
                sendLog('4. 카카오 API 스크립트 로드 완료');
                initMap();
            };
            
            script.onerror = function() {
                sendLog('4. 카카오 API 스크립트 로드 실패');
                sendLog('API 키 확인 필요: ${KAKAO_API_KEY}');
            };
            
            document.head.appendChild(script);

            function initMap() {
                try {
                    sendLog('5. 지도 초기화 시작');
                    
                    // kakao 객체 확인
                    if (typeof kakao === 'undefined') {
                        sendLog('5. ERROR: kakao 객체가 undefined');
                        return;
                    }
                    
                    if (typeof kakao.maps === 'undefined') {
                        sendLog('5. ERROR: kakao.maps 객체가 undefined');
                        return;
                    }
                    
                    sendLog('6. kakao.maps 객체 확인 완료');
                    
                    const container = document.getElementById('map');
                    if (!container) {
                        sendLog('6. ERROR: map 컨테이너를 찾을 수 없음');
                        return;
                    }
                    
                    sendLog('7. 지도 컨테이너 확인 완료');
                    
                    const options = {
                        center: new kakao.maps.LatLng(37.5665, 126.9780),
                        level: 3
                    };
                    
                    sendLog('8. 지도 옵션 설정 완료');
                    
                    const map = new kakao.maps.Map(container, options);
                    
                    sendLog('9. 지도 생성 완료! 🎉');
                    
                    // 마커 추가
                    const markerPosition = new kakao.maps.LatLng(37.5665, 126.9780);
                    const marker = new kakao.maps.Marker({
                        position: markerPosition,
                        title: '서울 시청'
                    });
                    
                    marker.setMap(map);
                    sendLog('10. 마커 추가 완료! 🎯');
                    
                    // 성공 메시지
                    if (window.ReactNativeWebView) {
                        window.ReactNativeWebView.postMessage(JSON.stringify({
                            type: 'success',
                            message: '지도 로드 성공!'
                        }));
                    }
                    
                } catch (error) {
                    sendLog('ERROR: ' + error.message);
                    sendLog('ERROR 스택: ' + error.stack);
                }
            }
            
            // 전역 에러 캐치
            window.onerror = function(msg, url, line, col, error) {
                sendLog('전역 에러: ' + msg + ' (라인: ' + line + ')');
                return false;
            };
            
        </script>
    </body>
    </html>
  `;

  const handleWebViewMessage = (event) => {
    try {
      const data = JSON.parse(event.nativeEvent.data);
      
      if (data.type === 'log') {
        addLog(data.message);
      } else if (data.type === 'success') {
        addLog('✅ ' + data.message);
        Alert.alert('성공!', data.message);
      }
    } catch (error) {
      addLog('메시지 파싱 오류: ' + error.message);
    }
  };

  const handleWebViewError = (syntheticEvent) => {
    const { nativeEvent } = syntheticEvent;
    addLog('웹뷰 오류: ' + nativeEvent.description);
  };

  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#fff" />
      
      {/* 로그 영역 */}
      <View style={[styles.logContainer, showMap && styles.logContainerSmall]}>
        <View style={styles.logHeader}>
          <Text style={styles.logTitle}>디버그 로그</Text>
          <View style={styles.buttonContainer}>
            <Button title="지우기" onPress={clearLogs} />
            <Button 
              title={showMap ? "지도 숨기기" : "지도 테스트"} 
              onPress={() => setShowMap(!showMap)} 
            />
          </View>
        </View>
        
        <ScrollView style={styles.logScroll} showsVerticalScrollIndicator={true}>
          {logs.length === 0 ? (
            <Text style={styles.noLogsText}>
              "지도 테스트" 버튼을 눌러 디버깅을 시작하세요
            </Text>
          ) : (
            logs.map((log, index) => (
              <Text key={index} style={styles.logText}>
                {log}
              </Text>
            ))
          )}
        </ScrollView>
      </View>

      {/* 지도 영역 */}
      {showMap && (
        <View style={styles.mapContainer}>
          <WebView
            source={{ html: debugHtml }}
            style={styles.webview}
            onMessage={handleWebViewMessage}
            onError={handleWebViewError}
            javaScriptEnabled={true}
            domStorageEnabled={true}
            mixedContentMode="compatibility"
            allowsInlineMediaPlaybook={true}
            originWhitelist={['*']}
          />
        </View>
      )}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
  },
  logContainer: {
    flex: 1,
    backgroundColor: '#f8f8f8',
    borderBottomWidth: 1,
    borderBottomColor: '#ddd',
  },
  logContainerSmall: {
    flex: 0,
    height: 250,
  },
  logHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 15,
    backgroundColor: '#e8e8e8',
    borderBottomWidth: 1,
    borderBottomColor: '#ccc',
  },
  logTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    flex: 1,
  },
  buttonContainer: {
    flexDirection: 'row',
    gap: 8,
  },
  logScroll: {
    flex: 1,
    padding: 10,
  },
  noLogsText: {
    fontSize: 14,
    color: '#666',
    textAlign: 'center',
    marginTop: 20,
    fontStyle: 'italic',
  },
  logText: {
    fontSize: 12,
    fontFamily: 'monospace',
    marginBottom: 3,
    color: '#333',
    lineHeight: 16,
  },
  mapContainer: {
    flex: 1,
    minHeight: 300,
  },
  webview: {
    flex: 1,
  },
});

export default DebugKakaoMap;