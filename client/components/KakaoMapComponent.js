import React, { useState, useEffect } from 'react';
import { View, StyleSheet } from 'react-native';
import { WebView } from 'react-native-webview';
import * as Location from 'expo-location';

const KakaoMapComponent = ({ 
  emotionData = [], 
  onMapClick, 
  onMarkerClick, 
  initialCenter,
  locationSelectMode = false,
  onLocationSelected,
  onLocationSelectCancel,
  style 
}) => {
  const [location, setLocation] = useState(null);
  const [mapHtml, setMapHtml] = useState('');

  const KAKAO_API_KEY = '36210fdb2fef5b829de5077859a3d333';

  useEffect(() => {
    getCurrentLocation();
  }, []);

  useEffect(() => {
    if (location || initialCenter) {
      generateMapHtml();
    }
  }, [location, emotionData, initialCenter, locationSelectMode]);

  const getCurrentLocation = async () => {
    try {
      let { status } = await Location.requestForegroundPermissionsAsync();
      if (status !== 'granted') {
        setLocation({ coords: { latitude: 37.5665, longitude: 126.9780 } });
        return;
      }

      let currentLocation = await Location.getCurrentPositionAsync({});
      setLocation(currentLocation);
    } catch (error) {
      console.error('위치 가져오기 실패:', error);
      setLocation({ coords: { latitude: 37.5665, longitude: 126.9780 } });
    }
  };

  const generateMapHtml = () => {
    const centerLat = initialCenter?.latitude || location?.coords?.latitude || 37.5665;
    const centerLng = initialCenter?.longitude || location?.coords?.longitude || 126.9780;

    const html = `
      <!DOCTYPE html>
      <html>
      <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <title>감정일기 지도</title>
          <style>
              body, html { 
                  margin: 0; 
                  padding: 0; 
                  width: 100%; 
                  height: 100%; 
              }
              #map { 
                  width: 100%; 
                  height: 100vh; 
              }
              /* 위치 선택 모드용 중앙 마커 */
              .center-marker {
                  position: absolute;
                  top: 50%;
                  left: 50%;
                  transform: translate(-50%, -100%);
                  z-index: 1000;
                  pointer-events: none;
                  font-size: 32px;
                  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.3));
                  display: ${locationSelectMode ? 'block' : 'none'};
              }
              /* 중앙 점 표시 */
              .center-dot {
                  position: absolute;
                  top: 50%;
                  left: 50%;
                  width: 4px;
                  height: 4px;
                  background: #FF6B35;
                  border-radius: 50%;
                  transform: translate(-50%, -50%);
                  z-index: 999;
                  display: ${locationSelectMode ? 'block' : 'none'};
              }
              /* 위치 선택 버튼들 */
              .location-controls {
                  position: absolute;
                  bottom: 20px;
                  left: 50%;
                  transform: translateX(-50%);
                  z-index: 1001;
                  display: ${locationSelectMode ? 'flex' : 'none'};
                  gap: 10px;
              }
              .control-button {
                  padding: 12px 24px;
                  border: none;
                  border-radius: 25px;
                  font-size: 16px;
                  font-weight: bold;
                  cursor: pointer;
                  box-shadow: 0 2px 8px rgba(0,0,0,0.2);
              }
              .confirm-button {
                  background: #FF6B35;
                  color: white;
              }
              .cancel-button {
                  background: white;
                  color: #666;
                  border: 1px solid #ddd;
              }
              /* 위치 정보 표시 */
              .location-info {
                  position: absolute;
                  top: 20px;
                  left: 50%;
                  transform: translateX(-50%);
                  background: rgba(0,0,0,0.8);
                  color: white;
                  padding: 8px 16px;
                  border-radius: 20px;
                  font-size: 12px;
                  z-index: 1002;
                  display: ${locationSelectMode ? 'block' : 'none'};
              }
          </style>
      </head>
      <body>
          <div id="map"></div>
          
          <!-- 위치 선택 모드 UI -->
          <div class="center-marker">📍</div>
          <div class="center-dot"></div>
          <div class="location-info" id="locationInfo">위치를 선택해주세요</div>
          <div class="location-controls">
              <button class="control-button cancel-button" onclick="cancelLocationSelect()">취소</button>
              <button class="control-button confirm-button" onclick="confirmLocationSelect()">확인</button>
          </div>
          
          <script src="https://dapi.kakao.com/v2/maps/sdk.js?appkey=${KAKAO_API_KEY}"></script>
          <script>
              let map;
              let currentCenter = { lat: ${centerLat}, lng: ${centerLng} };
              
              kakao.maps.load(function() {
                  const container = document.getElementById('map');
                  const options = {
                      center: new kakao.maps.LatLng(${centerLat}, ${centerLng}),
                      level: 4
                  };

                  map = new kakao.maps.Map(container, options);

                  // 현재 위치 마커 (위치 선택 모드가 아닐 때만)
                  ${location && !locationSelectMode ? `
                  const currentMarker = new kakao.maps.Marker({
                      position: new kakao.maps.LatLng(${location.coords.latitude}, ${location.coords.longitude}),
                      title: '현재 위치'
                  });
                  currentMarker.setMap(map);
                  ` : ''}

                  // 감정 마커들 추가 (위치 선택 모드가 아닐 때만)
                  ${!locationSelectMode ? `
                  const emotionMarkers = ${JSON.stringify(emotionData)};
                  
                  emotionMarkers.forEach((emotion, index) => {
                      const markerImage = createEmotionMarker(emotion.emotion);
                      
                      const marker = new kakao.maps.Marker({
                          position: new kakao.maps.LatLng(emotion.latitude, emotion.longitude),
                          title: emotion.title || '감정일기',
                          image: markerImage
                      });
                      
                      marker.setMap(map);
                      
                      kakao.maps.event.addListener(marker, 'click', function() {
                          if (window.ReactNativeWebView) {
                              window.ReactNativeWebView.postMessage(JSON.stringify({
                                  type: 'markerClick',
                                  data: emotion
                              }));
                          }
                      });
                  });
                  ` : ''}

                  // 지도 클릭 이벤트 (위치 선택 모드가 아닐 때만)
                  ${!locationSelectMode ? `
                  kakao.maps.event.addListener(map, 'click', function(mouseEvent) {
                      const latlng = mouseEvent.latLng;
                      
                      if (window.ReactNativeWebView) {
                          window.ReactNativeWebView.postMessage(JSON.stringify({
                              type: 'mapClick',
                              latitude: latlng.getLat(),
                              longitude: latlng.getLng()
                          }));
                      }
                  });
                  ` : ''}

                  // 위치 선택 모드일 때 지도 중심 변화 감지
                  ${locationSelectMode ? `
                  kakao.maps.event.addListener(map, 'center_changed', function() {
                      const center = map.getCenter();
                      currentCenter = {
                          lat: center.getLat(),
                          lng: center.getLng()
                      };
                      
                      // 좌표 정보 업데이트
                      updateLocationInfo(currentCenter.lat, currentCenter.lng);
                      
                      // React Native에 중심 좌표 전송
                      if (window.ReactNativeWebView) {
                          window.ReactNativeWebView.postMessage(JSON.stringify({
                              type: 'centerChanged',
                              latitude: currentCenter.lat,
                              longitude: currentCenter.lng
                          }));
                      }
                  });
                  
                  // 초기 위치 정보 표시
                  updateLocationInfo(currentCenter.lat, currentCenter.lng);
                  ` : ''}

                  // 지도 로드 완료 알림
                  if (window.ReactNativeWebView) {
                      window.ReactNativeWebView.postMessage(JSON.stringify({
                          type: 'mapReady'
                      }));
                  }
              });

              // 위치 정보 업데이트
              function updateLocationInfo(lat, lng) {
                  const infoElement = document.getElementById('locationInfo');
                  if (infoElement) {
                      infoElement.textContent = 
                          '위도: ' + lat.toFixed(6) + ', 경도: ' + lng.toFixed(6);
                  }
              }

              // 위치 선택 확인
              function confirmLocationSelect() {
                  if (window.ReactNativeWebView) {
                      window.ReactNativeWebView.postMessage(JSON.stringify({
                          type: 'locationConfirmed',
                          latitude: currentCenter.lat,
                          longitude: currentCenter.lng
                      }));
                  }
              }

              // 위치 선택 취소
              function cancelLocationSelect() {
                  if (window.ReactNativeWebView) {
                      window.ReactNativeWebView.postMessage(JSON.stringify({
                          type: 'locationCanceled'
                      }));
                  }
              }

              // 감정별 마커 이미지 생성
              function createEmotionMarker(emotion) {
                  const colors = {
                      happy: '#FFD700',
                      sad: '#4169E1',
                      angry: '#FF4500',
                      excited: '#FF69B4',
                      calm: '#32CD32',
                      anxious: '#9370DB',
                      love: '#FF1493',
                      default: '#808080'
                  };

                  const color = colors[emotion] || colors.default;
                  
                  const svgMarker = 
                      '<svg width="24" height="32" viewBox="0 0 24 32" xmlns="http://www.w3.org/2000/svg">' +
                      '<path d="M12 0C5.4 0 0 5.4 0 12c0 8 12 20 12 20s12-12 12-20c0-6.6-5.4-12-12-12z" fill="' + color + '" stroke="#fff" stroke-width="2"/>' +
                      '<circle cx="12" cy="12" r="6" fill="#fff"/>' +
                      '<text x="12" y="16" text-anchor="middle" font-size="12" fill="' + color + '">😊</text>' +
                      '</svg>';

                  const markerSize = new kakao.maps.Size(24, 32);
                  const markerOption = { offset: new kakao.maps.Point(12, 32) };

                  return new kakao.maps.MarkerImage(
                      'data:image/svg+xml;base64,' + btoa(svgMarker),
                      markerSize,
                      markerOption
                  );
              }
          </script>
      </body>
      </html>
    `;
    
    setMapHtml(html);
  };

  const handleWebViewMessage = (event) => {
    try {
      const data = JSON.parse(event.nativeEvent.data);
      
      switch (data.type) {
        case 'mapReady':
          console.log('지도 준비 완료');
          break;
        case 'mapClick':
          if (onMapClick && !locationSelectMode) {
            onMapClick(data.latitude, data.longitude);
          }
          break;
        case 'markerClick':
          if (onMarkerClick && !locationSelectMode) {
            onMarkerClick(data.data);
          }
          break;
        case 'centerChanged':
          // 위치 선택 모드에서 지도 중심 변화 (필요시 추가 처리)
          break;
        case 'locationConfirmed':
          if (onLocationSelected) {
            onLocationSelected(data.latitude, data.longitude);
          }
          break;
        case 'locationCanceled':
          if (onLocationSelectCancel) {
            onLocationSelectCancel();
          }
          break;
      }
    } catch (error) {
      console.error('웹뷰 메시지 파싱 오류:', error);
    }
  };

  if (!mapHtml) {
    return <View style={[styles.container, style]} />;
  }

  return (
    <View style={[styles.container, style]}>
      <WebView
        source={{ html: mapHtml }}
        style={styles.webview}
        onMessage={handleWebViewMessage}
        javaScriptEnabled={true}
        domStorageEnabled={true}
        startInLoadingState={true}
        originWhitelist={['*']}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
  webview: {
    flex: 1,
  },
});

export default KakaoMapComponent;