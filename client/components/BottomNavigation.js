import React from 'react';
import { View, TouchableOpacity, Text, StyleSheet } from 'react-native';
import { Ionicons } from '@expo/vector-icons';

const BottomNavigation = ({ selectedTab, onTabChange }) => {
  const tabs = [
    {
      id: 'home',
      title: '홈',
      icon: 'home',
      iconFocused: 'home'
    },
    {
      id: 'feed',
      title: '피드',
      icon: 'document-text-outline',
      iconFocused: 'document-text'
    },
    {
      id: 'my',
      title: 'MY',
      icon: 'person-outline',
      iconFocused: 'person'
    }
  ];

  const renderTab = (tab) => {
    const isSelected = selectedTab === tab.id;
    
    return (
      <TouchableOpacity
        key={tab.id}
        style={styles.tabItem}
        onPress={() => onTabChange(tab.id)}
        activeOpacity={0.7}
      >
        <View style={styles.tabIconContainer}>
          <Ionicons
            name={isSelected ? tab.iconFocused : tab.icon}
            size={24}
            color={isSelected ? '#FF6B35' : '#999'}
          />
        </View>
        <Text style={[
          styles.tabTitle,
          { color: isSelected ? '#FF6B35' : '#999' }
        ]}>
          {tab.title}
        </Text>
      </TouchableOpacity>
    );
  };

  return (
    <View style={styles.container}>
      <View style={styles.tabBar}>
        {tabs.map(renderTab)}
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    backgroundColor: '#fff',
    borderTopWidth: 1,
    borderTopColor: '#f0f0f0',
  },
  tabBar: {
    flexDirection: 'row',
    paddingBottom: 8,
    paddingTop: 8,
  },
  tabItem: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 8,
  },
  tabIconContainer: {
    marginBottom: 4,
  },
  tabTitle: {
    fontSize: 12,
    fontWeight: '500',
    textAlign: 'center',
  },
});

export default BottomNavigation;