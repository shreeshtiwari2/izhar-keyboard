import React, {useCallback, useMemo} from 'react';
import {
  Alert,
  Dimensions,
  FlatList,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import {NativeStackScreenProps} from '@react-navigation/native-stack';
import {RootStackParamList} from '../App';
import KeyboardBridge from '../modules/KeyboardBridge';
import {Sticker} from '../types';

// ---------------------------------------------------------------------------
// Dimensions
// ---------------------------------------------------------------------------

const SCREEN_WIDTH = Dimensions.get('window').width;
const NUM_COLUMNS = 3;
// 16px horizontal padding on each side, 8px gap between items, 3 columns
const ITEM_SIZE =
  Math.floor((SCREEN_WIDTH - 32 - (NUM_COLUMNS - 1) * 8) / NUM_COLUMNS);

// ---------------------------------------------------------------------------
// Bottom bar height — used to pad the FlatList content so items aren't hidden
// ---------------------------------------------------------------------------

const BOTTOM_BAR_HEIGHT = 48;

// ---------------------------------------------------------------------------
// StickerGrid item
// ---------------------------------------------------------------------------

interface StickerItemProps {
  sticker: Sticker;
}

function StickerItem({sticker}: StickerItemProps): React.JSX.Element {
  const handlePress = useCallback(async () => {
    try {
      await KeyboardBridge.sendSticker(sticker.localPath ?? '');
    } catch (_error) {
      Alert.alert(
        'Switch keyboard',
        'Please switch to Izhar keyboard in your chat first.',
        [{text: 'OK', style: 'default'}],
      );
    }
  }, [sticker.localPath]);

  return (
    <TouchableOpacity
      activeOpacity={0.7}
      style={styles.stickerItem}
      onPress={handlePress}
      accessibilityRole="button"
      accessibilityLabel={`Send ${sticker.fileName} sticker`}>
      <View style={styles.stickerPlaceholder}>
        <Text style={styles.stickerEmoji}>🎭</Text>
      </View>
      <Text style={styles.stickerName} numberOfLines={1}>
        {sticker.fileName}
      </Text>
    </TouchableOpacity>
  );
}

// ---------------------------------------------------------------------------
// StickerPackScreen
// ---------------------------------------------------------------------------

type Props = NativeStackScreenProps<RootStackParamList, 'StickerPack'>;

export default function StickerPackScreen({route}: Props): React.JSX.Element {
  const {packId} = route.params;

  const stickers: Sticker[] = useMemo<Sticker[]>(
    () => [
      {
        id: 's1',
        packId,
        fileName: 'namaste.webp',
        keywords: ['hello', 'hi', 'greet'],
      },
      {
        id: 's2',
        packId,
        fileName: 'jugaad.webp',
        keywords: ['clever', 'hack'],
      },
      {
        id: 's3',
        packId,
        fileName: 'chai.webp',
        keywords: ['tea', 'chai', 'break'],
      },
      {
        id: 's4',
        packId,
        fileName: 'yaar.webp',
        keywords: ['friend', 'buddy'],
      },
      {
        id: 's5',
        packId,
        fileName: 'arre.webp',
        keywords: ['surprise', 'what'],
      },
      {
        id: 's6',
        packId,
        fileName: 'boss.webp',
        keywords: ['boss', 'work'],
      },
    ],
    [packId],
  );

  const renderItem = useCallback(
    ({item}: {item: Sticker}) => <StickerItem sticker={item} />,
    [],
  );

  const keyExtractor = useCallback((item: Sticker) => item.id, []);

  return (
    <View style={styles.container}>
      <FlatList<Sticker>
        data={stickers}
        keyExtractor={keyExtractor}
        renderItem={renderItem}
        numColumns={NUM_COLUMNS}
        contentContainerStyle={styles.listContent}
        showsVerticalScrollIndicator={false}
        columnWrapperStyle={styles.columnWrapper}
      />

      {/* Bottom info bar */}
      <View style={styles.bottomBar}>
        <Text style={styles.bottomBarText}>
          Open any chat → tap keyboard icon → select Izhar
        </Text>
      </View>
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
    paddingTop: 16,
    paddingBottom: BOTTOM_BAR_HEIGHT + 16,
  },
  columnWrapper: {
    gap: 8,
    marginBottom: 8,
  },

  // Sticker item
  stickerItem: {
    width: ITEM_SIZE,
    alignItems: 'center',
  },
  stickerPlaceholder: {
    width: ITEM_SIZE,
    height: ITEM_SIZE,
    backgroundColor: '#FFF3EE',
    borderRadius: 8,
    alignItems: 'center',
    justifyContent: 'center',
  },
  stickerEmoji: {
    fontSize: 40,
  },
  stickerName: {
    marginTop: 4,
    fontSize: 12,
    color: '#999999',
    textAlign: 'center',
    width: ITEM_SIZE,
  },

  // Bottom info bar
  bottomBar: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    height: BOTTOM_BAR_HEIGHT,
    backgroundColor: '#FFFFFF',
    borderTopWidth: 1,
    borderTopColor: '#EBEBEB',
    alignItems: 'center',
    justifyContent: 'center',
    paddingHorizontal: 16,
  },
  bottomBarText: {
    fontSize: 12,
    color: '#AAAAAA',
    textAlign: 'center',
  },
});
