import React, { useState } from 'react';
import { 
  View, 
  StyleSheet, 
  SafeAreaView, 
  StatusBar, 
  Alert,
  TouchableOpacity,
  Text
} from 'react-native';
import KakaoMapComponent from '../components/KakaoMapComponent';
import SearchBar from '../components/SearchBar';
import BottomNavigation from '../components/BottomNavigation';

const HomeScreen = ({ navigation }) => {
  const [emotionData, setEmotionData] = useState([
    {
      id: 1,
      latitude: 37.5665,
      longitude: 126.9780,
      emotion: 'happy',
      title: '오늘 기분 좋은 일이 있었어요!',
      content: '친구들과 맛있는 점심을 먹었습니다.',
      date: '2025-01-10',
      address: '서울시 중구 세종대로 110'
    },
    {
      id: 2,
      latitude: 37.5701,
      longitude: 126.9977,
      emotion: 'excited',
      title: '새로운 카페 발견!',
      content: '분위기 좋은 카페에서 커피 한 잔의 여유',
      date: '2025-01-09',
      address: '서울시 종로구 인사동길 12'
    },
    {
      id: 3,
      latitude: 37.5633,
      longitude: 126.9822,
      emotion: 'calm',
      title: '평온한 산책',
      content: '한강 공원에서 여유로운 시간을 보냈어요',
      date: '2025-01-08',
      address: '서울시 중구 한강대로 40'
    }
  ]);

  const [selectedTab, setSelectedTab] = useState('home');
  const [locationSelectMode, setLocationSelectMode] = useState(false);

  // 지도 클릭 핸들러
  const handleMapClick = (latitude, longitude) => {
    Alert.alert(
      '📝 감정일기 작성',
      '이 위치에 감정일기를 작성하시겠습니까?',
      [
        { text: '취소', style: 'cancel' },
        { 
          text: '작성하기', 
          onPress: () => openEmotionDiary(latitude, longitude)
        }
      ]
    );
  };

  // 마커 클릭 핸들러
  const handleMarkerClick = (emotionItem) => {
    Alert.alert(
      emotionItem.title,
      `${emotionItem.content}\n\n📍 ${emotionItem.address}\n📅 ${emotionItem.date}`,
      [
        { text: '닫기', style: 'cancel' },
        { text: '상세보기', onPress: () => openEmotionDetail(emotionItem) }
      ]
    );
  };

  // 위치 선택 모드 활성화
  const handleLocationSelect = () => {
    setLocationSelectMode(true);
  };

  // 위치 선택 완료
  const handleLocationSelected = (latitude, longitude) => {
    setLocationSelectMode(false);
    
    Alert.alert(
      '📍 위치 선택 완료',
      `선택된 위치:\n위도: ${latitude.toFixed(6)}\n경도: ${longitude.toFixed(6)}\n\n이 위치에 감정일기를 작성하시겠습니까?`,
      [
        { text: '다시 선택', onPress: () => setLocationSelectMode(true) },
        { 
          text: '감정일기 작성', 
          onPress: () => openEmotionDiary(latitude, longitude)
        }
      ]
    );
  };

  // 위치 선택 취소
  const handleLocationSelectCancel = () => {
    setLocationSelectMode(false);
  };

  // 감정일기 작성 화면으로 이동
  const openEmotionDiary = (latitude, longitude) => {
    console.log('감정일기 작성:', latitude, longitude);
    // 나중에 navigation.navigate('EmotionDiary', { latitude, longitude }); 로 구현
    Alert.alert('개발 중', `감정일기 작성 화면을 구현 예정입니다.\n\n선택된 위치:\n위도: ${latitude.toFixed(6)}\n경도: ${longitude.toFixed(6)}`);
  };

  // 감정일기 상세보기
  const openEmotionDetail = (emotionItem) => {
    console.log('상세보기:', emotionItem);
    // 나중에 navigation.navigate('EmotionDetail', { emotion: emotionItem }); 로 구현
    Alert.alert('개발 중', '상세보기 화면을 구현 예정입니다.');
  };

  // 검색 핸들러
  const handleSearch = (searchText) => {
    console.log('검색:', searchText);
    Alert.alert('검색 기능', `"${searchText}" 검색 기능을 구현 예정입니다.`);
  };

  // 감정일기 추가 버튼
  const handleAddEmotion = () => {
    Alert.alert(
      '📝 감정일기 추가',
      '어떤 방식으로 추가하시겠습니까?',
      [
        { text: '취소', style: 'cancel' },
        { text: '현재 위치', onPress: () => openEmotionDiary(37.5665, 126.9780) },
        { text: '위치 직접 선택', onPress: () => setLocationSelectMode(true) }
      ]
    );
  };

  // 탭 변경 핸들러
  const handleTabChange = (tab) => {
    setSelectedTab(tab);
    // 나중에 navigation.navigate(tab); 로 구현
    if (tab !== 'home') {
      Alert.alert('개발 중', `${tab} 화면을 구현 예정입니다.`);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="dark-content" backgroundColor="#fff" />
      
      {/* 검색바 */}
      <SearchBar 
        onSearch={handleSearch}
        onLocationSelect={handleLocationSelect}
        placeholder="장소, 주소를 검색해주세요!"
      />
      
      {/* 지도 영역 */}
      <View style={styles.mapContainer}>
        <KakaoMapComponent
          emotionData={emotionData}
          onMapClick={handleMapClick}
          onMarkerClick={handleMarkerClick}
          locationSelectMode={locationSelectMode}
          onLocationSelected={handleLocationSelected}
          onLocationSelectCancel={handleLocationSelectCancel}
          style={styles.map}
        />
        
        {/* 감정일기 추가 플로팅 버튼 (위치 선택 모드가 아닐 때만) */}
        {!locationSelectMode && (
          <TouchableOpacity 
            style={styles.addButton}
            onPress={handleAddEmotion}
            activeOpacity={0.8}
          >
            <Text style={styles.addButtonText}>여기 왔다감 {'>'}</Text>
          </TouchableOpacity>
        )}
        
        {/* 위치 선택 모드 안내 */}
        {locationSelectMode && (
          <View style={styles.locationSelectGuide}>
            <Text style={styles.guideText}>📍 지도를 움직여서 위치를 선택해주세요</Text>
          </View>
        )}
      </View>
      
      {/* 하단 네비게이션 */}
      <BottomNavigation 
        selectedTab={selectedTab}
        onTabChange={handleTabChange}
      />
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
  },
  mapContainer: {
    flex: 1,
    position: 'relative',
  },
  map: {
    flex: 1,
  },
  addButton: {
    position: 'absolute',
    bottom: 30,
    right: 20,
    width: 120,
    height: 48,
    borderRadius: 28,
    backgroundColor: '#FF6B35',
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 4,
  },
  addButtonText: {
    fontSize: 16,
    color: '#fff',
  },
  locationSelectGuide: {
    position: 'absolute',
    top: 20,
    left: 20,
    right: 20,
    backgroundColor: 'rgba(255, 107, 53, 0.9)',
    paddingHorizontal: 16,
    paddingVertical: 12,
    borderRadius: 25,
    alignItems: 'center',
    elevation: 5,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 3,
  },
  guideText: {
    color: '#fff',
    fontSize: 14,
    fontWeight: 'bold',
    textAlign: 'center',
  },
});

export default HomeScreen;