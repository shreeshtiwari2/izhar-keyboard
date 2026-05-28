import React, {useCallback, useEffect, useState} from 'react';
import {
  FlatList,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import {NativeStackScreenProps} from '@react-navigation/native-stack';
import {RootStackParamList} from '../App';
import KeyboardBridge from '../modules/KeyboardBridge';
import {StickerPack} from '../types';

// ---------------------------------------------------------------------------
// Mock data
// ---------------------------------------------------------------------------

const MOCK_PACKS: StickerPack[] = [
  {
    id: 'pack1',
    name: 'Bollywood Vibes',
    description: '20 iconic expressions from the big screen',
    isPremium: false,
    stickers: [],
  },
  {
    id: 'pack2',
    name: 'Desi Office',
    description: 'For the everyday 9-to-5 struggle',
    isPremium: false,
    stickers: [],
  },
  {
    id: 'pack3',
    name: 'Shaadi Season',
    description: 'Perfect for wedding reactions',
    isPremium: true,
    price: 29,
    stickers: [],
  },
];

// ---------------------------------------------------------------------------
// StickerPackCard sub-component
// ---------------------------------------------------------------------------

interface StickerPackCardProps {
  pack: StickerPack;
  onPress: (pack: StickerPack) => void;
}

function StickerPackCard({pack, onPress}: StickerPackCardProps): React.JSX.Element {
  const handlePress = useCallback(() => onPress(pack), [onPress, pack]);

  const thumbnailBg = pack.isPremium
    ? styles.thumbnailPremium
    : styles.thumbnailFree;

  const priceLabel = pack.isPremium ? `₹${pack.price ?? ''}` : 'FREE';
  const priceBadgeStyle = pack.isPremium
    ? styles.badgePremium
    : styles.badgeFree;
  const priceBadgeTextStyle = pack.isPremium
    ? styles.badgePremiumText
    : styles.badgeFreeText;

  return (
    <TouchableOpacity
      activeOpacity={0.75}
      style={styles.card}
      onPress={handlePress}
      accessibilityRole="button"
      accessibilityLabel={`Open ${pack.name} sticker pack`}>
      {/* Thumbnail */}
      <View style={[styles.thumbnail, thumbnailBg]}>
        <Text style={styles.thumbnailLetter}>{pack.name.charAt(0)}</Text>
      </View>

      {/* Info */}
      <View style={styles.cardInfo}>
        <Text style={styles.packName} numberOfLines={1}>
          {pack.name}
        </Text>
        <Text style={styles.packDescription} numberOfLines={2}>
          {pack.description}
        </Text>

        {/* Bottom row */}
        <View style={styles.cardFooter}>
          <Text style={styles.stickerCount}>
            {pack.stickers.length === 0
              ? '— stickers'
              : `${pack.stickers.length} stickers`}
          </Text>
          <View style={[styles.badge, priceBadgeStyle]}>
            <Text style={[styles.badgeText, priceBadgeTextStyle]}>
              {priceLabel}
            </Text>
          </View>
        </View>
      </View>
    </TouchableOpacity>
  );
}

// ---------------------------------------------------------------------------
// HomeScreen
// ---------------------------------------------------------------------------

type Props = NativeStackScreenProps<RootStackParamList, 'Home'>;

export default function HomeScreen({navigation}: Props): React.JSX.Element {
  const [keyboardActive, setKeyboardActive] = useState<boolean>(false);

  useEffect(() => {
    let cancelled = false;
    KeyboardBridge.isKeyboardActive().then(active => {
      if (!cancelled) {
        setKeyboardActive(active);
      }
    });
    return () => {
      cancelled = true;
    };
  }, []);

  const handleSetupPress = useCallback(() => {
    KeyboardBridge.openKeyboardSettings().catch(() => {
      // Settings screen failed to open — nothing actionable to show the user.
    });
  }, []);

  const handlePackPress = useCallback(
    (pack: StickerPack) => {
      navigation.navigate('StickerPack', {
        packId: pack.id,
        packName: pack.name,
      });
    },
    [navigation],
  );

  const renderItem = useCallback(
    ({item}: {item: StickerPack}) => (
      <StickerPackCard pack={item} onPress={handlePackPress} />
    ),
    [handlePackPress],
  );

  const keyExtractor = useCallback((item: StickerPack) => item.id, []);

  const ListHeader = (
    <View>
      {/* Setup Banner */}
      {keyboardActive ? (
        <View style={styles.activePill}>
          <Text style={styles.activePillText}>✓ Izhar is active</Text>
        </View>
      ) : (
        <TouchableOpacity
          activeOpacity={0.85}
          style={styles.setupBanner}
          onPress={handleSetupPress}
          accessibilityRole="button"
          accessibilityLabel="Enable Izhar Keyboard — set up in 2 quick steps">
          <View style={styles.setupBannerContent}>
            <Text style={styles.setupBannerTitle}>Enable Izhar Keyboard</Text>
            <Text style={styles.setupBannerSubtitle}>
              Set up in 2 quick steps
            </Text>
          </View>
          <Text style={styles.setupBannerArrow}>→</Text>
        </TouchableOpacity>
      )}

      {/* Section header */}
      <Text style={styles.sectionHeader}>Sticker Packs</Text>
    </View>
  );

  return (
    <View style={styles.container}>
      <FlatList<StickerPack>
        data={MOCK_PACKS}
        keyExtractor={keyExtractor}
        renderItem={renderItem}
        ListHeaderComponent={ListHeader}
        contentContainerStyle={styles.listContent}
        showsVerticalScrollIndicator={false}
      />
    </View>
  );
}

// ---------------------------------------------------------------------------
// Styles
// ---------------------------------------------------------------------------

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F5F5F5',
  },
  listContent: {
    paddingHorizontal: 16,
    paddingBottom: 24,
  },

  // Active pill
  activePill: {
    alignSelf: 'flex-start',
    marginTop: 16,
    marginBottom: 8,
    backgroundColor: '#E6F9EE',
    borderRadius: 20,
    paddingVertical: 6,
    paddingHorizontal: 14,
  },
  activePillText: {
    color: '#1A7F4B',
    fontSize: 13,
    fontWeight: '600',
  },

  // Setup banner
  setupBanner: {
    marginTop: 16,
    marginBottom: 8,
    backgroundColor: '#FF6B35',
    borderRadius: 12,
    padding: 16,
    flexDirection: 'row',
    alignItems: 'center',
    // Shadow (Android)
    elevation: 3,
    // Shadow (iOS)
    shadowColor: '#FF6B35',
    shadowOffset: {width: 0, height: 2},
    shadowOpacity: 0.35,
    shadowRadius: 4,
  },
  setupBannerContent: {
    flex: 1,
  },
  setupBannerTitle: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '700',
    marginBottom: 2,
  },
  setupBannerSubtitle: {
    color: '#FFE0CC',
    fontSize: 13,
  },
  setupBannerArrow: {
    color: '#FFFFFF',
    fontSize: 22,
    fontWeight: '700',
    marginLeft: 12,
  },

  // Section header
  sectionHeader: {
    marginTop: 20,
    marginBottom: 10,
    fontSize: 18,
    fontWeight: '700',
    color: '#1A1A2E',
  },

  // Card
  card: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    padding: 16,
    marginBottom: 8,
    elevation: 2,
    shadowColor: '#000000',
    shadowOffset: {width: 0, height: 1},
    shadowOpacity: 0.08,
    shadowRadius: 3,
  },
  thumbnail: {
    width: 60,
    height: 60,
    borderRadius: 8,
    alignItems: 'center',
    justifyContent: 'center',
    marginRight: 14,
  },
  thumbnailFree: {
    backgroundColor: '#FFE0CC',
  },
  thumbnailPremium: {
    backgroundColor: '#FFD700',
  },
  thumbnailLetter: {
    fontSize: 24,
    fontWeight: '700',
    color: '#1A1A2E',
  },
  cardInfo: {
    flex: 1,
  },
  packName: {
    fontSize: 16,
    fontWeight: '700',
    color: '#1A1A2E',
    marginBottom: 3,
  },
  packDescription: {
    fontSize: 14,
    color: '#777777',
    marginBottom: 8,
    lineHeight: 19,
  },
  cardFooter: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  stickerCount: {
    fontSize: 12,
    color: '#AAAAAA',
  },

  // Price badge
  badge: {
    borderRadius: 4,
    paddingVertical: 2,
    paddingHorizontal: 7,
  },
  badgeFree: {
    backgroundColor: '#E6F9EE',
  },
  badgePremium: {
    backgroundColor: '#FFF3EE',
    borderWidth: 1,
    borderColor: '#FF6B35',
  },
  badgeText: {
    fontSize: 11,
    fontWeight: '700',
  },
  badgeFreeText: {
    color: '#1A7F4B',
  },
  badgePremiumText: {
    color: '#FF6B35',
  },
});
